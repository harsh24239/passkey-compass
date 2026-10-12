package com.passkeycompass.data.backup

import com.passkeycompass.core.security.session.VaultSession
import com.passkeycompass.data.vault.DirectorySync
import com.passkeycompass.data.vault.EncryptedVaultRepository
import com.passkeycompass.domain.vault.VaultEntry
import com.passkeycompass.domain.vault.VaultEntryId
import java.io.IOException
import java.util.concurrent.CancellationException
import java.nio.file.Files
import kotlin.coroutines.Continuation
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.coroutines.startCoroutine
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class RecoveryMetadataStoreTest {
    @Test
    fun `export alone never records readiness and a confirmed kit survives reopening`() = Fixture().use { f ->
        val kit = f.source.createKit(f.key)
        assertEquals(RecoveryCoverage.NOT_CHECKED, f.source.readiness().coverage)
        val checked = f.source.confirmKit(kit.receipt!!, kit.encryptedBackup, f.key)
        assertEquals(RecoveryCoverage.CURRENT, checked.coverage)
        assertEquals(1L, checked.kitNumber)
        assertEquals(1_000L, checked.checkedAtMillis)
        val reopened = RecoveryMetadataStore(EncryptedVaultRepository(f.file, f.session), DirectorySync { })
        assertEquals(checked, reopened.readiness())
        val bytes = f.root.resolve(RecoveryMetadataStore.FILE_NAME).readBytes().decodeToString()
        assertFalse(bytes.contains(f.entry.password))
        assertFalse(bytes.contains(checked.epoch!!))
    }

    @Test
    fun `saved edits and deletes make coverage stale while reads do not`() = Fixture().use { f ->
        val kit = f.source.createKit(f.key)
        f.source.confirmKit(kit.receipt!!, kit.encryptedBackup, f.key)
        runSuspend { f.repository.listSummaries() }
        assertEquals(RecoveryCoverage.CURRENT, f.source.readiness().coverage)
        runSuspend { f.repository.save(f.entry.copy(notes = "updated synthetic notes")) }
        assertEquals(RecoveryCoverage.STALE, f.source.readiness().coverage)
        val newer = f.source.createKit(f.key)
        f.source.confirmKit(newer.receipt!!, newer.encryptedBackup, f.key)
        runSuspend { f.repository.delete(f.entry.id) }
        assertEquals(RecoveryCoverage.STALE, f.source.readiness().coverage)
    }

    @Test
    fun `change between export and confirmation cannot be recorded as current`() = Fixture().use { f ->
        val kit = f.source.createKit(f.key)
        runSuspend { f.repository.save(f.entry.copy(password = "changed-synthetic-password")) }
        assertEquals(RecoveryCoverage.STALE, f.source.confirmKit(kit.receipt!!, kit.encryptedBackup, f.key).coverage)
    }

    @Test
    fun `repeat kits rotate epoch and reconfirmation is idempotent`() = Fixture().use { f ->
        val first = f.source.createKit(f.key)
        val one = f.source.confirmKit(first.receipt!!, first.encryptedBackup, f.key)
        assertEquals(one, f.source.confirmKit(first.receipt, first.encryptedBackup, f.key))
        val secondKey = ByteArray(32) { 8 }
        val second = f.source.createKit(secondKey)
        val two = f.source.confirmKit(second.receipt!!, second.encryptedBackup, secondKey)
        assertEquals(2L, two.kitNumber)
        assertNotEquals(one.epoch, two.epoch)
        assertEquals(1, BackupRestoreService().preview(first.encryptedBackup, f.key).accountCount)
        assertFailsWith<PortableBackupContainer.PortableBackupAuthenticationException> { BackupRestoreService().preview(first.encryptedBackup, secondKey) }
        secondKey.fill(0)
    }

    @Test
    fun `wrong key mismatched receipts and damaged files never write a check`() = Fixture().use { f ->
        val first = f.source.createKit(f.key)
        val second = f.source.createKit(f.key)
        assertFailsWith<Exception> { f.source.confirmKit(first.receipt!!, first.encryptedBackup, ByteArray(32) { 3 }) }
        assertFailsWith<IllegalArgumentException> { f.source.confirmKit(first.receipt!!, second.encryptedBackup, f.key) }
        val damaged = first.encryptedBackup.copyOf().also { it[it.lastIndex] = (it.last().toInt() xor 1).toByte() }
        assertFailsWith<IllegalArgumentException> { f.source.confirmKit(first.receipt!!, damaged, f.key) }
        assertEquals(RecoveryCoverage.NOT_CHECKED, f.source.readiness().coverage)
    }

    @Test
    fun `metadata tampering is unavailable and only a new authenticated kit repairs it`() = Fixture().use { f ->
        val first = f.source.createKit(f.key)
        f.source.confirmKit(first.receipt!!, first.encryptedBackup, f.key)
        val file = f.root.resolve(RecoveryMetadataStore.FILE_NAME)
        file.writeBytes(file.readBytes().also { it[it.lastIndex] = (it.last().toInt() xor 1).toByte() })
        assertEquals(RecoveryCoverage.UNAVAILABLE, f.source.readiness().coverage)
        val next = f.source.createKit(f.key)
        assertEquals(RecoveryCoverage.CURRENT, f.source.confirmKit(next.receipt!!, next.encryptedBackup, f.key).coverage)
    }

    @Test
    fun `failure or revocation before metadata publication preserves the previous record`() = Fixture().use { f ->
        val first = f.source.createKit(f.key)
        f.source.confirmKit(first.receipt!!, first.encryptedBackup, f.key)
        val before = f.root.resolve(RecoveryMetadataStore.FILE_NAME).readBytes()
        val failing = PortableBackupService(f.repository, RecoveryMetadataStore(f.repository, DirectorySync { }, beforePublish = { throw IOException("Synthetic failure") }))
        val next = failing.createKit(f.key)
        assertFailsWith<RecoveryMetadataException> { failing.confirmKit(next.receipt!!, next.encryptedBackup, f.key) }
        assertContentEquals(before, f.root.resolve(RecoveryMetadataStore.FILE_NAME).readBytes())
        val revoked = PortableBackupService(f.repository, RecoveryMetadataStore(f.repository, DirectorySync { }, beforePublish = f.session::close))
        val aborted = revoked.createKit(f.key)
        assertFailsWith<RecoveryMetadataException> { revoked.confirmKit(aborted.receipt!!, aborted.encryptedBackup, f.key) }
        assertContentEquals(before, f.root.resolve(RecoveryMetadataStore.FILE_NAME).readBytes())
        assertTrue(f.root.listFiles().orEmpty().none { it.name.endsWith(".tmp") })
    }

    @Test
    fun `cancellation immediately before metadata rename preserves the previous checked kit`() = Fixture().use { f ->
        val first = f.source.createKit(f.key)
        f.source.confirmKit(first.receipt!!, first.encryptedBackup, f.key)
        val before = f.root.resolve(RecoveryMetadataStore.FILE_NAME).readBytes()
        var cancelled = false
        val source = PortableBackupService(f.repository, RecoveryMetadataStore(f.repository, DirectorySync { }, beforePublish = { cancelled = true }))
        val next = source.createKit(f.key)
        assertFailsWith<CancellationException> {
            source.confirmKit(next.receipt!!, next.encryptedBackup, f.key) { if (cancelled) throw CancellationException() }
        }
        assertContentEquals(before, f.root.resolve(RecoveryMetadataStore.FILE_NAME).readBytes())
        assertTrue(f.root.listFiles().orEmpty().none { it.name.endsWith(".tmp") })
    }

    @Test
    fun `reconfirming a renamed record must retry its failed directory sync without incrementing the kit`() = Fixture().use { f ->
        var failSync = true
        var syncs = 0
        val source = PortableBackupService(f.repository, RecoveryMetadataStore(f.repository, DirectorySync {
            syncs++
            if (failSync) throw IOException("Synthetic fsync failure")
        }))
        val kit = source.createKit(f.key)
        repeat(2) { assertFailsWith<RecoveryMetadataException> { source.confirmKit(kit.receipt!!, kit.encryptedBackup, f.key) } }
        failSync = false
        val result = source.confirmKit(kit.receipt!!, kit.encryptedBackup, f.key)
        assertEquals(3, syncs)
        assertEquals(1L, result.kitNumber)
        assertEquals(RecoveryCoverage.CURRENT, result.coverage)
    }

    private class Fixture : AutoCloseable {
        val root = Files.createTempDirectory("recovery-metadata-test").toFile()
        val file = root.resolve("vault.snapshot.v1")
        val session = VaultSession.open(ByteArray(32) { 7 })
        val key = ByteArray(32) { 9 }
        val entry = VaultEntry(VaultEntryId("synthetic"), "Synthetic", "fake-user", "fake-password", "fake-note", 1_000, 1_000)
        val repository = EncryptedVaultRepository.createNew(file, session, listOf(entry), DirectorySync { })
        val source = PortableBackupService(repository, RecoveryMetadataStore(repository, DirectorySync { }, { 1_000L }))
        override fun close() { key.fill(0); session.close(); root.deleteRecursively() }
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
