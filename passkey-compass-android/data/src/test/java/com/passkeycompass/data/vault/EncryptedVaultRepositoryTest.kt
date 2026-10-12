package com.passkeycompass.data.vault

import com.passkeycompass.core.security.session.VaultSession
import com.passkeycompass.domain.vault.VaultEntry
import com.passkeycompass.domain.vault.VaultEntryId
import kotlin.coroutines.Continuation
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.coroutines.startCoroutine
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertContentEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.security.GeneralSecurityException

class EncryptedVaultRepositoryTest {
    @Test
    fun `entries survive repository reads and search while file remains encrypted`() {
        val directory = Files.createTempDirectory("passkey-vault-test").toFile()
        val file = File(directory, "vault.snapshot")
        val session = VaultSession.open(ByteArray(VaultSession.KEY_BYTES) { (it + 3).toByte() })
        try {
            EncryptedVaultRepository.createNew(file, session, directorySync = DirectorySync { })
            val repository = EncryptedVaultRepository(file, session, directorySync = DirectorySync { })
            runSuspend { repository.save(entry("example", "example.test", "synthetic-password")) }
            runSuspend { repository.save(entry("mail", "mail.test", "another-synthetic-password")) }

            val summaries = runSuspend { repository.listSummaries() }
            assertEquals(listOf("example.test", "mail.test"), summaries.map { it.title })
            assertEquals(1, runSuspend { repository.listSummaries("MAIL") }.size)
            assertEquals("synthetic-password", runSuspend { repository.get(VaultEntryId("example")) }?.password)
            assertTrue(file.isFile)
            assertFalse(file.readBytes().decodeToString().contains("synthetic-password"))

            runSuspend { repository.delete(VaultEntryId("example")) }
            assertEquals(null, runSuspend { repository.get(VaultEntryId("example")) })
        } finally {
            session.close()
            directory.deleteRecursively()
        }
    }

    @Test
    fun `modified encrypted file is rejected`() {
        val directory = Files.createTempDirectory("passkey-vault-tamper-test").toFile()
        val file = File(directory, "vault.snapshot")
        val session = VaultSession.open(ByteArray(VaultSession.KEY_BYTES) { it.toByte() })
        try {
            EncryptedVaultRepository.createNew(file, session, directorySync = DirectorySync { })
            val repository = EncryptedVaultRepository(file, session, directorySync = DirectorySync { })
            runSuspend { repository.save(entry("example", "example.test", "synthetic-password")) }
            val modified = file.readBytes().also { bytes -> bytes[bytes.lastIndex] = (bytes.last().toInt() xor 1).toByte() }
            file.writeBytes(modified)

            assertFailsWith<GeneralSecurityException> { runSuspend { repository.listSummaries() } }
        } finally {
            session.close()
            directory.deleteRecursively()
        }
    }

    @Test
    fun `snapshot codec rejects trailing and truncated data`() {
        val encoded = VaultSnapshotCodec.encode(listOf(entry("example", "example.test", "synthetic-password")))

        assertFailsWith<IllegalArgumentException> {
            VaultSnapshotCodec.decode(encoded + byteArrayOf(1))
        }
        assertFailsWith<IllegalArgumentException> {
            VaultSnapshotCodec.decode(encoded.copyOf(encoded.size - 1))
        }
    }

    @Test
    fun `missing configured vault is not treated as an empty vault`() {
        val directory = Files.createTempDirectory("passkey-vault-missing-test").toFile()
        val file = File(directory, "vault.snapshot")
        val session = VaultSession.open(ByteArray(VaultSession.KEY_BYTES) { 4 })
        try {
            val repository = EncryptedVaultRepository(file, session)

            assertFailsWith<IllegalStateException> {
                runSuspend { repository.listSummaries() }
            }
        } finally {
            session.close()
            directory.deleteRecursively()
        }
    }

    @Test
    fun `every write interruption leaves a complete old or new snapshot with accurate uncertainty`() {
        for (failurePoint in VaultWriteCheckpoint.entries) {
            WriteFixture().use { f ->
                val before = f.file.readBytes()
                val repository = EncryptedVaultRepository(f.file, f.session, directorySync = DirectorySync { }, checkpoint = {
                    if (it == failurePoint) throw IOException("Synthetic write interruption")
                })
                val error = runCatching { runSuspend { repository.save(entry("new", "synthetic.test", "fake-new-password")) } }.exceptionOrNull()
                assertTrue(error != null)
                val reopened = EncryptedVaultRepository(f.file, f.session)
                if (failurePoint == VaultWriteCheckpoint.TEMPORARY_SYNCED) {
                    assertTrue(error !is VaultWriteUncertainException)
                    assertContentEquals(before, f.file.readBytes())
                    assertEquals(null, runSuspend { reopened.get(VaultEntryId("new")) })
                } else {
                    assertTrue(error is VaultWriteUncertainException)
                    assertEquals("fake-new-password", runSuspend { reopened.get(VaultEntryId("new")) }?.password)
                }
                assertEquals("fake-original-password", runSuspend { reopened.get(VaultEntryId("old")) }?.password)
                assertTrue(f.directory.listFiles().orEmpty().none { it.name.endsWith(".tmp") })
                assertFalse(f.file.readBytes().decodeToString().contains("fake-new-password"))
            }
        }
    }

    @Test
    fun `directory sync failure retains authenticated data instead of rolling back or claiming success`() = WriteFixture().use { f ->
        val repository = EncryptedVaultRepository(f.file, f.session, directorySync = DirectorySync { throw IOException("Synthetic fsync failure") })
        assertFailsWith<VaultWriteUncertainException> { runSuspend { repository.delete(VaultEntryId("old")) } }
        val restarted = EncryptedVaultRepository(f.file, f.session)
        restarted.validate()
        assertEquals(null, runSuspend { restarted.get(VaultEntryId("old")) })
    }

    @Test
    fun `revocation after temporary file sync prevents replacement`() = WriteFixture().use { f ->
        val before = f.file.readBytes()
        val repository = EncryptedVaultRepository(f.file, f.session, directorySync = DirectorySync { }, checkpoint = {
            if (it == VaultWriteCheckpoint.TEMPORARY_SYNCED) f.session.close()
        })
        assertFailsWith<IllegalStateException> { runSuspend { repository.delete(VaultEntryId("old")) } }
        assertContentEquals(before, f.file.readBytes())
        assertTrue(f.directory.listFiles().orEmpty().none { it.name.endsWith(".tmp") })
    }

    @Test
    fun `uncertain initialization preserves the complete candidate instead of deleting it`() {
        val root = Files.createTempDirectory("vault-initialization-failure-test").toFile()
        val session = VaultSession.open(ByteArray(32) { 5 })
        try {
            val file = root.resolve("vault.snapshot.v1")
            assertFailsWith<VaultWriteUncertainException> {
                EncryptedVaultRepository.createNew(file, session, directorySync = DirectorySync { throw IOException("Synthetic fsync failure") })
            }
            assertTrue(file.isFile)
            EncryptedVaultRepository(file, session).validate()
        } finally { session.close(); root.deleteRecursively() }
    }

    @Test
    fun `save reports success only after the replacement directory is synced`() = WriteFixture().use { f ->
        val events = mutableListOf<String>()
        val repository = EncryptedVaultRepository(f.file, f.session,
            directorySync = DirectorySync { directory -> assertEquals(f.directory, directory); events += "fsync" },
            checkpoint = { events += it.name },
        )
        runSuspend { repository.save(entry("new", "synthetic.test", "fake-new-password")) }
        events += "returned"
        assertEquals(listOf("TEMPORARY_SYNCED", "SNAPSHOT_RENAMED", "fsync", "DIRECTORY_SYNCED", "returned"), events)
    }

    private class WriteFixture : AutoCloseable {
        val directory = Files.createTempDirectory("vault-write-boundary-test").toFile()
        val file = directory.resolve("vault.snapshot.v1")
        val session = VaultSession.open(ByteArray(32) { 5 })
        init {
            val old = VaultEntry(VaultEntryId("old"), "Synthetic old", "fake-user", "fake-original-password", "fake-note", 1_000, 1_000)
            EncryptedVaultRepository.createNew(file, session, listOf(old), DirectorySync { })
        }
        override fun close() { session.close(); directory.deleteRecursively() }
    }

    private fun entry(id: String, title: String, password: String) = VaultEntry(
        id = VaultEntryId(id),
        title = title,
        username = "synthetic-user",
        password = password,
        notes = "synthetic test note",
        createdAtEpochMillis = 1_000,
        updatedAtEpochMillis = 1_000,
    )

    private fun <T> runSuspend(block: suspend () -> T): T {
        var completionResult: Result<T>? = null
        block.startCoroutine(object : Continuation<T> {
            override val context = EmptyCoroutineContext
            override fun resumeWith(result: Result<T>) { completionResult = result }
        })
        return checkNotNull(completionResult).getOrThrow()
    }
}
