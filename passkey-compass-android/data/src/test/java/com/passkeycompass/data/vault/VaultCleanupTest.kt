package com.passkeycompass.data.vault

import com.passkeycompass.core.security.session.VaultSession
import com.passkeycompass.data.backup.PortableBackupService
import com.passkeycompass.data.backup.RecoveryMetadataStore
import com.passkeycompass.domain.vault.VaultEntry
import com.passkeycompass.domain.vault.VaultEntryId
import java.io.IOException
import java.nio.file.Files
import java.util.concurrent.CancellationException
import kotlin.coroutines.Continuation
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.coroutines.startCoroutine
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class VaultCleanupTest {
    @Test
    fun `review is read only and removal preserves active files key and unrelated items`() = Fixture().use { f ->
        val before = f.binding.snapshotFile.readBytes()
        val plan = f.cleanup.inspect()
        assertTrue(f.root.resolve("vault.snapshot.v1").isFile)
        assertEquals(1, plan.oldVaultCopies)
        assertEquals(1, plan.obsoleteKeys)
        val result = f.cleanup.remove(plan)
        assertEquals(0, result.failedGroups)
        assertEquals(1, result.removedKeys)
        assertFalse(f.root.resolve("vault.snapshot.v1").exists())
        assertTrue(f.binding.keyAlias in f.keys.values)
        assertTrue("unrelated-feature-key" in f.keys.values)
        assertContentEquals(before, f.binding.snapshotFile.readBytes())
        assertTrue(f.binding.envelopeFile.isFile)
        assertTrue(f.root.resolve("unrelated.txt").isFile)
        assertFalse(f.cleanup.inspect().hasRemovableItems)
    }

    @Test
    fun `stale or missing metadata and missing unlock proof block removal`() = Fixture().use { f ->
        val plan = f.cleanup.inspect()
        runSuspend { f.repository.save(f.entry.copy(notes = "changed synthetic notes")) }
        assertFailsWith<CleanupNotReadyException> { f.cleanup.remove(plan) }
        f.checkKit()
        f.root.resolve("vault-generations/${f.binding.generationId}/${RecoveryMetadataStore.FILE_NAME}").delete()
        assertFailsWith<CleanupNotReadyException> { f.cleanup.inspect() }
        f.checkKit()
        val unproven = EncryptedVaultRepository(f.binding.snapshotFile, f.session)
        assertFailsWith<CleanupNotReadyException> { VaultCleanupController(unproven, f.generations, RecoveryMetadataStore(unproven, DirectorySync { }), f.keys).inspect() }
        assertTrue(VaultBinding.LEGACY_KEY_ALIAS in f.keys.values)
    }

    @Test
    fun `changed envelopes missing active keys and invalid selectors fail closed`() = Fixture().use { f ->
        val plan = f.cleanup.inspect()
        val envelope = f.binding.envelopeFile.readBytes()
        f.binding.envelopeFile.writeBytes(envelope.copyOf().also { it[10] = (it[10].toInt() xor 1).toByte() })
        assertFailsWith<CleanupChangedException> { f.cleanup.remove(plan) }
        f.binding.envelopeFile.writeBytes(envelope)
        f.keys.values.remove(f.binding.keyAlias)
        assertFailsWith<CleanupNotReadyException> { f.cleanup.inspect() }
        f.keys.values += f.binding.keyAlias
        f.root.resolve(VaultGenerationStorage.POINTER_FILE).writeBytes(byteArrayOf(1))
        assertFailsWith<IllegalArgumentException> { f.cleanup.remove(plan) }
        assertTrue(VaultBinding.LEGACY_KEY_ALIAS in f.keys.values)
    }

    @Test
    fun `unknown generation contents and symlinks preserve their corresponding keys`() = Fixture().use { f ->
        val unknownId = "a".repeat(32)
        val linkedId = "b".repeat(32)
        val parent = f.root.resolve("vault-generations")
        parent.resolve(unknownId).mkdir()
        parent.resolve("$unknownId/unknown.bin").writeBytes(byteArrayOf(1))
        Files.createSymbolicLink(parent.resolve(linkedId).toPath(), f.binding.directory.toPath())
        val unknownAlias = "passkey_compass_restore_${unknownId}_v1"
        val linkedAlias = "passkey_compass_restore_${linkedId}_v1"
        f.keys.values += setOf(unknownAlias, linkedAlias)
        val plan = f.cleanup.inspect()
        assertEquals(2, plan.preservedItems)
        f.cleanup.remove(plan)
        assertTrue(unknownAlias in f.keys.values && linkedAlias in f.keys.values)
        assertTrue(parent.resolve("$unknownId/unknown.bin").isFile)
        assertTrue(f.binding.snapshotFile.isFile)
    }

    @Test
    fun `orphan stages aliases and inactive selector temporaries can be removed`() = Fixture().use { f ->
        val orphan = "c".repeat(32)
        val aliasOnly = "d".repeat(32)
        val parent = f.root.resolve("vault-generations")
        parent.resolve(orphan).mkdir()
        parent.resolve("$orphan/vault.snapshot.v1").writeBytes(byteArrayOf(1))
        f.keys.values += "passkey_compass_restore_${aliasOnly}_v1"
        f.root.resolve(".active-vault-generation.v1.$orphan.tmp").writeBytes(byteArrayOf(1))
        f.cleanup.remove(f.cleanup.inspect())
        assertFalse(parent.resolve(orphan).exists())
        assertFalse("passkey_compass_restore_${aliasOnly}_v1" in f.keys.values)
        assertFalse(f.root.resolve(".active-vault-generation.v1.$orphan.tmp").exists())
    }

    @Test
    fun `key deletion failure preserves files and a fresh review can retry`() = Fixture().use { f ->
        f.keys.fail = VaultBinding.LEGACY_KEY_ALIAS
        val partial = f.cleanup.remove(f.cleanup.inspect())
        assertEquals(1, partial.failedGroups)
        assertTrue(f.root.resolve("vault.snapshot.v1").isFile)
        f.keys.fail = null
        assertEquals(0, f.cleanup.remove(f.cleanup.inspect()).failedGroups)
        assertFalse(f.root.resolve("vault.snapshot.v1").exists())
    }

    @Test
    fun `interruption after deleting a retired key leaves retryable files and active selection intact`() = Fixture().use { f ->
        val controller = VaultCleanupController(f.repository, f.generations, f.metadata, f.keys) { if (it == "KEY_REMOVED") throw IOException("Synthetic interruption") }
        assertEquals(1, controller.remove(controller.inspect()).failedGroups)
        assertTrue(f.root.resolve("vault.snapshot.v1").isFile)
        assertTrue(f.binding.keyAlias in f.keys.values)
        assertFalse(VaultBinding.LEGACY_KEY_ALIAS in f.keys.values)
        assertEquals(0, f.cleanup.remove(f.cleanup.inspect()).failedGroups)
    }

    @Test
    fun `every cleanup interruption preserves a readable current vault and supports fresh inventory retry`() {
        for (failurePoint in listOf("KEY_REMOVED", "FILES_REMOVED", "DELETION_SYNCED")) {
            Fixture().use { f ->
                val snapshot = f.binding.snapshotFile.readBytes()
                val envelope = f.binding.envelopeFile.readBytes()
                val controller = VaultCleanupController(f.repository, f.generations, f.metadata, f.keys) {
                    if (it == failurePoint) throw IOException("Synthetic removal interruption")
                }
                assertEquals(1, controller.remove(controller.inspect()).failedGroups)
                val restarted = VaultGenerationStorage(f.root, DirectorySync { }).activeBinding()
                assertEquals(f.binding, restarted)
                assertContentEquals(snapshot, restarted.snapshotFile.readBytes())
                assertContentEquals(envelope, restarted.envelopeFile.readBytes())
                assertTrue(restarted.keyAlias in f.keys.values)
                assertEquals(f.entry, runSuspend { f.repository.get(f.entry.id) })
                assertEquals(com.passkeycompass.data.backup.RecoveryCoverage.CURRENT, f.metadata.readiness().coverage)
                assertEquals(0, f.cleanup.remove(f.cleanup.inspect()).failedGroups)
                assertFalse(f.cleanup.inspect().hasRemovableItems)
            }
        }
    }

    @Test
    fun `new activation after review cannot delete the newly selected key or old reviewed copies`() = Fixture().use { f ->
        val plan = f.cleanup.inspect()
        val target = f.generations.captureTarget()
        val snapshot = VaultSnapshotCodec.encode(listOf(f.entry))
        try {
            val stage = f.generations.stage(RestoreGeneration.create(), snapshot, f.session, f.envelope)
            f.generations.activate(stage, target, true, f.session)
            f.keys.values += stage.generation.keyAlias
            assertFailsWith<CleanupChangedException> { f.cleanup.remove(plan) }
            assertTrue(stage.generation.keyAlias in f.keys.values)
            assertTrue(f.binding.keyAlias in f.keys.values)
            assertTrue(VaultBinding.LEGACY_KEY_ALIAS in f.keys.values)
            assertTrue(f.root.resolve("vault.snapshot.v1").isFile)
        } finally { snapshot.fill(0) }
    }

    @Test
    fun `inventory change and revoked sessions never delete reviewed keys`() = Fixture().use { f ->
        val plan = f.cleanup.inspect()
        f.keys.values += "new-unrelated-key"
        assertFailsWith<CleanupChangedException> { f.cleanup.remove(plan) }
        f.keys.values.remove("new-unrelated-key")
        f.session.close()
        assertFailsWith<IllegalStateException> { f.cleanup.remove(plan) }
        assertTrue(VaultBinding.LEGACY_KEY_ALIAS in f.keys.values)
    }

    @Test
    fun `cancellation before first removal preserves all candidates`() = Fixture().use { f ->
        assertFailsWith<CancellationException> { f.cleanup.remove(f.cleanup.inspect()) { throw CancellationException() } }
        assertTrue(f.root.resolve("vault.snapshot.v1").isFile)
        assertTrue(VaultBinding.LEGACY_KEY_ALIAS in f.keys.values)
    }

    @Test
    fun `failure to settle current selection durability prevents any key deletion`() = Fixture().use { f ->
        val storage = VaultGenerationStorage(f.root, DirectorySync { throw IOException("Synthetic durability failure") })
        val controller = VaultCleanupController(f.repository, storage, f.metadata, f.keys)
        assertFailsWith<IOException> { controller.remove(controller.inspect()) }
        assertTrue(VaultBinding.LEGACY_KEY_ALIAS in f.keys.values)
        assertTrue(f.root.resolve("vault.snapshot.v1").isFile)
    }

    @Test
    fun `same path repositories serialize mutation against metadata and removal`() = Fixture().use { f ->
        val otherSession = VaultSession.open(ByteArray(32) { 7 })
        val other = EncryptedVaultRepository(f.binding.snapshotFile, otherSession, directorySync = DirectorySync { })
        val attempted = java.util.concurrent.CountDownLatch(1)
        var worker: Thread? = null
        val controller = VaultCleanupController(f.repository, f.generations, f.metadata, f.keys) { point ->
            if (point == "KEY_REMOVED") {
                worker = Thread { attempted.countDown(); runSuspend { other.save(f.entry.copy(notes = "later synthetic edit")) } }.also(Thread::start)
                assertTrue(attempted.await(2, java.util.concurrent.TimeUnit.SECONDS))
                val deadline = System.nanoTime() + 2_000_000_000
                while (worker.state != Thread.State.BLOCKED && System.nanoTime() < deadline) Thread.sleep(1)
                assertEquals(Thread.State.BLOCKED, worker.state)
            }
        }
        controller.remove(controller.inspect())
        worker!!.join(2_000)
        assertFalse(worker.isAlive)
        otherSession.close()
        assertEquals(com.passkeycompass.data.backup.RecoveryCoverage.STALE, f.metadata.readiness().coverage)
    }

    private class Fixture : AutoCloseable {
        val root = Files.createTempDirectory("vault-cleanup-test").toFile()
        val session = VaultSession.open(ByteArray(32) { 7 })
        val oldSession = VaultSession.open(ByteArray(32) { 8 })
        val entry = VaultEntry(VaultEntryId("synthetic"), "Synthetic", "fake-user", "fake-password", "fake-note", 1_000, 1_000)
        val envelope = ByteArray(66) { 1 }
        val generations = VaultGenerationStorage(root, DirectorySync { })
        val binding: VaultBinding
        val repository: EncryptedVaultRepository
        val metadata: RecoveryMetadataStore
        val keys = FakeKeys()
        val cleanup: VaultCleanupController
        init {
            EncryptedVaultRepository.createNew(root.resolve("vault.snapshot.v1"), oldSession, listOf(entry), DirectorySync { })
            root.resolve("device-vault-key-envelope.v1").writeBytes(envelope)
            root.resolve("unrelated.txt").writeText("synthetic unrelated data")
            val target = generations.captureTarget()
            val snapshot = VaultSnapshotCodec.encode(listOf(entry))
            val stage = generations.stage(RestoreGeneration.create(), snapshot, session, envelope)
            snapshot.fill(0)
            generations.activate(stage, target, true, session)
            binding = generations.activeBinding()
            // Synthetic authenticated-envelope proof; Android wrapping is device-only.
            repository = EncryptedVaultRepository(binding.snapshotFile, session, VaultBinding.envelopeDigest(envelope), DirectorySync { })
            metadata = RecoveryMetadataStore(repository, DirectorySync { })
            keys.values += setOf(binding.keyAlias, VaultBinding.LEGACY_KEY_ALIAS, "unrelated-feature-key")
            checkKit()
            cleanup = VaultCleanupController(repository, generations, metadata, keys)
        }
        fun checkKit() {
            val key = ByteArray(32) { 9 }
            val source = PortableBackupService(repository, metadata)
            val kit = source.createKit(key)
            source.confirmKit(kit.receipt!!, kit.encryptedBackup, key)
            key.fill(0)
        }
        override fun close() { session.close(); oldSession.close(); root.deleteRecursively() }
    }
    private class FakeKeys : VaultKeyAliases {
        val values = mutableSetOf<String>()
        var fail: String? = null
        override fun aliases() = values.toSet()
        override fun delete(alias: String) { if (alias == fail) throw IOException("Synthetic key deletion failure"); values.remove(alias) }
    }
    companion object {
        private fun <T> runSuspend(block: suspend () -> T): T {
            var completion: Result<T>? = null
            block.startCoroutine(object : Continuation<T> {
                override val context = EmptyCoroutineContext
                override fun resumeWith(result: Result<T>) { completion = result }
            })
            return checkNotNull(completion).getOrThrow()
        }
    }
}
