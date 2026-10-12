package com.passkeycompass.data.backup

import com.passkeycompass.core.crypto.RecoveryKeyCodec
import com.passkeycompass.core.security.session.VaultSession
import com.passkeycompass.data.vault.EncryptedVaultRepository
import com.passkeycompass.data.vault.DirectorySync
import com.passkeycompass.domain.vault.VaultEntry
import com.passkeycompass.domain.vault.VaultEntryId
import java.security.GeneralSecurityException
import java.io.File
import java.nio.file.Files
import kotlin.coroutines.Continuation
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.coroutines.startCoroutine
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PortableBackupContainerTest {
    @Test
    fun `backup round trip authenticates capsule and snapshot`() {
        val material = RecoveryKeyCodec.generate()
        val secret = material.copySecret()
        val snapshot = "synthetic encrypted-vault snapshot bytes".encodeToByteArray()
        try {
            val encoded = PortableBackupContainer.create(snapshot, secret)
            val restored = PortableBackupContainer.restore(encoded, secret)

            assertContentEquals(snapshot, restored)
            assertFalse(encoded.decodeToString().contains(material.display))
            assertFalse(encoded.decodeToString().contains("synthetic encrypted-vault"))
            restored.fill(0)
        } finally {
            secret.fill(0)
            material.close()
        }
    }

    @Test
    fun `wrong recovery key and tampering are rejected`() {
        val material = RecoveryKeyCodec.generate()
        val secret = material.copySecret()
        val wrongSecret = secret.copyOf().also { it[0] = (it[0].toInt() xor 1).toByte() }
        val encoded = PortableBackupContainer.create(byteArrayOf(1, 2, 3), secret)
        try {
            assertFailsWith<GeneralSecurityException> {
                PortableBackupContainer.restore(encoded, wrongSecret)
            }
            assertFailsWith<GeneralSecurityException> {
                PortableBackupContainer.restore(encoded.copyOf().also { it[it.lastIndex] = (it.last().toInt() xor 1).toByte() }, secret)
            }
        } finally {
            secret.fill(0)
            wrongSecret.fill(0)
            material.close()
        }
    }

    @Test
    fun `unsupported versions trailing bytes and invalid lengths are rejected`() {
        val material = RecoveryKeyCodec.generate()
        val secret = material.copySecret()
        val encoded = PortableBackupContainer.create(byteArrayOf(4, 5, 6), secret)
        try {
            assertFailsWith<IllegalArgumentException> {
                PortableBackupContainer.restore(encoded.copyOf().also { it[4] = 2 }, secret)
            }
            assertFailsWith<IllegalArgumentException> {
                PortableBackupContainer.restore(encoded + byteArrayOf(1), secret)
            }
            assertFailsWith<IllegalArgumentException> {
                PortableBackupContainer.create(ByteArray(0), secret)
            }
            assertTrue(encoded.size < PortableBackupContainer.MAX_FILE_BYTES)
        } finally {
            secret.fill(0)
            material.close()
        }
    }

    @Test
    fun `every public context field and encrypted region is authenticated`() {
        val key = ByteArray(32) { (it + 1).toByte() }
        val encoded = PortableBackupContainer.create(byteArrayOf(1, 2, 3), key)
        try {
            // Salt, epoch, both nonces, capsule bytes/tag, snapshot bytes/tag.
            for (offset in listOf(6, 22, 38, 50, 66, 98, 114, encoded.lastIndex)) {
                val corrupted = encoded.copyOf().also { it[offset] = (it[offset].toInt() xor 1).toByte() }
                assertFailsWith<PortableBackupContainer.PortableBackupAuthenticationException> {
                    PortableBackupContainer.restore(corrupted, key)
                }
            }
            assertFailsWith<IllegalArgumentException> {
                PortableBackupContainer.restore(encoded.copyOf().also { it[0] = 0 }, key)
            }
        } finally {
            key.fill(0)
        }
    }

    @Test
    fun `repository snapshot export feeds the portable service`() {
        val directory = Files.createTempDirectory("portable-backup-service-test").toFile()
        val file = File(directory, "vault.snapshot")
        val session = VaultSession.open(ByteArray(VaultSession.KEY_BYTES) { (it + 5).toByte() })
        val material = RecoveryKeyCodec.generate()
        val secret = material.copySecret()
        try {
            EncryptedVaultRepository.createNew(file, session, directorySync = DirectorySync { })
            val repository = EncryptedVaultRepository(file, session, directorySync = DirectorySync { })
            runSuspend {
                repository.save(
                    VaultEntry(
                        id = VaultEntryId("backup-entry"),
                        title = "Synthetic Backup Test",
                        username = "synthetic-user",
                        password = "synthetic-password",
                        notes = "synthetic note",
                        createdAtEpochMillis = 1_000,
                        updatedAtEpochMillis = 1_000,
                    ),
                )
            }
            val service = PortableBackupService(repository)
            val encoded = service.createBackup(secret)
            val restored = service.restoreEntries(encoded, secret)

            assertEquals(1, restored.size)
            assertEquals("synthetic-password", restored.single().password)
        } finally {
            secret.fill(0)
            material.close()
            session.close()
            directory.deleteRecursively()
        }
    }

    private fun <T> runSuspend(block: suspend () -> T): T {
        var completion: Result<T>? = null
        block.startCoroutine(object : Continuation<T> {
            override val context = EmptyCoroutineContext
            override fun resumeWith(result: Result<T>) { completion = result }
        })
        return checkNotNull(completion).getOrThrow()
    }
}
