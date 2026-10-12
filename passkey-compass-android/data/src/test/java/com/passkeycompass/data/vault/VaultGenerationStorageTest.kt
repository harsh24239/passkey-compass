package com.passkeycompass.data.vault

import com.passkeycompass.core.security.session.VaultSession
import com.passkeycompass.domain.vault.VaultEntry
import com.passkeycompass.domain.vault.VaultEntryId
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.security.GeneralSecurityException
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

class VaultGenerationStorageTest {
    // JVM tests verify publication/order/failure handling, not Android fsync durability.
    private val directorySync = DirectorySync { }

    @Test
    fun `activation selects a fresh key generation and preserves the complete old vault`() {
        Fixture().use { f ->
            val storage = VaultGenerationStorage(f.root, directorySync)
            val target = storage.captureTarget()
            val generation = RestoreGeneration.create()
            val stage = storage.stage(generation, f.snapshot, f.newSession, f.envelope)
            assertEquals(null, storage.activeBinding().generationId)
            storage.activate(stage, target, true, f.newSession)

            val restarted = VaultGenerationStorage(f.root, directorySync)
            val binding = restarted.activeBinding()
            assertEquals(generation.id, binding.generationId)
            assertNotEquals(VaultBinding.LEGACY_KEY_ALIAS, binding.keyAlias)
            assertEquals(f.newEntry, runSuspend { EncryptedVaultRepository(binding.snapshotFile, f.newSession).get(f.newEntry.id) })
            assertFailsWith<GeneralSecurityException> { EncryptedVaultRepository(binding.snapshotFile, f.oldSession).validate() }
            assertContentEquals(f.oldCiphertext, f.root.resolve("vault.snapshot.v1").readBytes())
            assertEquals(f.oldEntry, runSuspend { EncryptedVaultRepository(f.root.resolve("vault.snapshot.v1"), f.oldSession).get(f.oldEntry.id) })
            assertFalse(binding.snapshotFile.readBytes().decodeToString().contains(f.newEntry.password))
            assertFailsWith<IllegalStateException> { storage.discard(generation) }
        }
    }

    @Test
    fun `a new phone can activate without replacement but abandoned staging is never selected`() {
        Fixture(oldVault = false).use { f ->
            val storage = VaultGenerationStorage(f.root, directorySync)
            val target = storage.captureTarget()
            assertFalse(target.occupied)
            val stage = storage.stage(RestoreGeneration.create(), f.snapshot, f.newSession, f.envelope)
            assertFalse(VaultGenerationStorage(f.root, directorySync).activeBinding().snapshotFile.exists())
            storage.activate(stage, target, false, f.newSession)
            assertTrue(VaultGenerationStorage(f.root, directorySync).activeBinding().snapshotFile.isFile)
        }
    }

    @Test
    fun `replacement must be explicit and stale targets cannot replace a newer activation`() {
        Fixture().use { f ->
            val storage = VaultGenerationStorage(f.root, directorySync)
            val target = storage.captureTarget()
            val first = storage.stage(RestoreGeneration.create(), f.snapshot, f.newSession, f.envelope)
            val second = storage.stage(RestoreGeneration.create(), f.snapshot, f.newSession, f.envelope)
            assertFailsWith<IllegalArgumentException> { storage.activate(first, target, false, f.newSession) }
            assertEquals(null, storage.activeBinding().generationId)
            storage.activate(first, target, true, f.newSession)
            assertFailsWith<RestoreTargetChangedException> { storage.activate(second, target, true, f.newSession) }
            assertEquals(first.generation.id, storage.activeBinding().generationId)
        }
    }

    @Test
    fun `every injected interruption leaves an old or new complete selection after restart`() {
        for (failurePoint in RestoreCheckpoint.entries) {
            Fixture().use { f ->
                val storage = VaultGenerationStorage(f.root, directorySync) { if (it == failurePoint) throw IOException("Synthetic interruption") }
                val target = storage.captureTarget()
                val generation = RestoreGeneration.create()
                val failure = runCatching {
                    val staged = storage.stage(generation, f.snapshot, f.newSession, f.envelope)
                    storage.activate(staged, target, true, f.newSession)
                }.exceptionOrNull()
                assertTrue(failure != null, "No failure at $failurePoint")
                val binding = VaultGenerationStorage(f.root, directorySync).activeBinding()
                if (failurePoint in setOf(RestoreCheckpoint.POINTER_RENAMED, RestoreCheckpoint.ACTIVATION_SYNCED)) {
                    assertTrue(failure is RestoreActivationUncertainException)
                    assertEquals(generation.id, binding.generationId)
                    assertContentEquals(f.envelope, binding.envelopeFile.readBytes())
                    EncryptedVaultRepository(binding.snapshotFile, f.newSession).validate()
                } else {
                    assertEquals(null, binding.generationId)
                    EncryptedVaultRepository(binding.snapshotFile, f.oldSession).validate()
                }
                assertContentEquals(f.oldCiphertext, f.root.resolve("vault.snapshot.v1").readBytes())
                assertFalse(f.root.listFiles().orEmpty().any { it.name.endsWith(".tmp") })
            }
        }
    }

    @Test
    fun `directory sync failure after rename reports uncertainty and retains both generations`() {
        Fixture().use { f ->
            var renamed = false
            val sync = DirectorySync { if (renamed && it == f.root) throw IOException("Synthetic directory fsync failure") }
            val storage = VaultGenerationStorage(f.root, sync) { if (it == RestoreCheckpoint.POINTER_RENAMED) renamed = true }
            val target = storage.captureTarget()
            val stage = storage.stage(RestoreGeneration.create(), f.snapshot, f.newSession, f.envelope)
            assertFailsWith<RestoreActivationUncertainException> { storage.activate(stage, target, true, f.newSession) }
            EncryptedVaultRepository(VaultGenerationStorage(f.root, directorySync).activeBinding().snapshotFile, f.newSession).validate()
            assertContentEquals(f.oldCiphertext, f.root.resolve("vault.snapshot.v1").readBytes())
        }
    }

    @Test
    fun `missing durability sync never yields a stage capability or activates files`() {
        Fixture().use { f ->
            val storage = VaultGenerationStorage(f.root, DirectorySync { throw IOException("Synthetic fsync failure") })
            assertFailsWith<IOException> { storage.stage(RestoreGeneration.create(), f.snapshot, f.newSession, f.envelope) }
            assertEquals(null, VaultGenerationStorage(f.root, directorySync).activeBinding().generationId)
        }
    }

    @Test
    fun `revoking the session before pointer publication keeps old selection`() {
        Fixture().use { f ->
            val storage = VaultGenerationStorage(f.root, directorySync) { if (it == RestoreCheckpoint.POINTER_SYNCED) f.newSession.close() }
            val target = storage.captureTarget()
            val stage = storage.stage(RestoreGeneration.create(), f.snapshot, f.newSession, f.envelope)
            assertFailsWith<IllegalStateException> { storage.activate(stage, target, true, f.newSession) }
            assertEquals(null, VaultGenerationStorage(f.root, directorySync).activeBinding().generationId)
            assertContentEquals(f.oldCiphertext, f.root.resolve("vault.snapshot.v1").readBytes())
        }
    }

    @Test
    fun `corrupt pointers fail closed and can be recovered only by explicit activation`() {
        Fixture().use { f ->
            f.root.resolve(VaultGenerationStorage.POINTER_FILE).writeBytes("PCGP-invalid-pointer".encodeToByteArray())
            val storage = VaultGenerationStorage(f.root, directorySync)
            assertFailsWith<IllegalArgumentException> { storage.activeBinding() }
            val target = storage.captureTarget()
            assertTrue(target.occupied)
            val stage = storage.stage(RestoreGeneration.create(), f.snapshot, f.newSession, f.envelope)
            assertFailsWith<IllegalArgumentException> { storage.activate(stage, target, false, f.newSession) }
            storage.activate(stage, target, true, f.newSession)
            assertEquals(stage.generation.id, VaultGenerationStorage(f.root, directorySync).activeBinding().generationId)
        }
    }

    @Test
    fun `traversal identifiers and appended selector data are rejected without legacy fallback`() {
        Fixture().use { f ->
            val file = f.root.resolve(VaultGenerationStorage.POINTER_FILE)
            val header = byteArrayOf(0x50, 0x43, 0x47, 0x50, 1)
            file.writeBytes(header + ("../" + "a".repeat(29)).encodeToByteArray())
            assertFailsWith<IllegalArgumentException> { VaultGenerationStorage(f.root, directorySync).activeBinding() }
            file.writeBytes(header + "a".repeat(33).encodeToByteArray())
            assertFailsWith<IllegalArgumentException> { VaultGenerationStorage(f.root, directorySync).activeBinding() }
        }
    }

    @Test
    fun `dangling selector symlinks are occupied invalid state rather than absent configuration`() {
        Fixture(oldVault = false).use { f ->
            Files.createSymbolicLink(f.root.resolve(VaultGenerationStorage.POINTER_FILE).toPath(), f.root.resolve("missing-pointer").toPath())
            val storage = VaultGenerationStorage(f.root, directorySync)
            assertTrue(storage.captureTarget().occupied)
            assertFailsWith<IllegalArgumentException> { storage.activeBinding() }
        }
    }

    @Test
    fun `staged envelope and snapshot tampering never reaches activation`() {
        for (filename in listOf("device-vault-key-envelope.v1", "vault.snapshot.v1")) {
            Fixture().use { f ->
                val storage = VaultGenerationStorage(f.root, directorySync)
                val target = storage.captureTarget()
                val stage = storage.stage(RestoreGeneration.create(), f.snapshot, f.newSession, f.envelope)
                val file = f.root.resolve("vault-generations/${stage.generation.id}/$filename")
                file.writeBytes(file.readBytes().also { it[it.lastIndex] = (it.last().toInt() xor 1).toByte() })
                assertTrue(runCatching { storage.activate(stage, target, true, f.newSession) }.isFailure)
                assertEquals(null, storage.activeBinding().generationId)
            }
        }
    }

    @Test
    fun `success syncs the complete generation before syncing the active selector`() {
        Fixture().use { f ->
            val synced = mutableListOf<File>()
            val events = mutableListOf<RestoreCheckpoint>()
            val storage = VaultGenerationStorage(f.root, DirectorySync { synced += it }, events::add)
            val target = storage.captureTarget()
            val stage = storage.stage(RestoreGeneration.create(), f.snapshot, f.newSession, f.envelope)
            storage.activate(stage, target, true, f.newSession)
            assertEquals(RestoreCheckpoint.entries.toList(), events)
            val generationDirectory = f.root.resolve("vault-generations/${stage.generation.id}")
            assertEquals(listOf(f.root, generationDirectory, generationDirectory, f.root.resolve("vault-generations"), f.root), synced)
        }
    }

    private class Fixture(oldVault: Boolean = true) : AutoCloseable {
        val root = Files.createTempDirectory("passkey-generation-test").toFile()
        val oldSession = VaultSession.open(ByteArray(32) { 1 })
        val newSession = VaultSession.open(ByteArray(32) { 2 })
        val oldEntry = entry("old", "synthetic-old-password")
        val newEntry = entry("restored", "  🔐 synthetic-restored-password  ")
        val snapshot = VaultSnapshotCodec.encode(listOf(newEntry))
        // Synthetic envelope framing; Android Keystore wrapping is device-only.
        val envelope = ByteArray(66) { 3 }.also { it[0] = 1 }
        val oldCiphertext: ByteArray
        init {
            if (oldVault) {
                EncryptedVaultRepository.createNew(root.resolve("vault.snapshot.v1"), oldSession, listOf(oldEntry), DirectorySync { })
                root.resolve("device-vault-key-envelope.v1").writeBytes(envelope)
            }
            oldCiphertext = if (oldVault) root.resolve("vault.snapshot.v1").readBytes() else byteArrayOf()
        }
        override fun close() { snapshot.fill(0); oldSession.close(); newSession.close(); root.deleteRecursively() }
    }

    companion object {
        private fun entry(id: String, password: String) = VaultEntry(VaultEntryId(id), "Synthetic $id", "fake-user", password, "fake-note", 1_000, 1_000)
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
