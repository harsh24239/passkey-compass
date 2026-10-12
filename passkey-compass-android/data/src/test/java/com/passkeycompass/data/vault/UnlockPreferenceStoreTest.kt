package com.passkeycompass.data.vault

import com.passkeycompass.core.security.session.VaultSession
import com.passkeycompass.domain.UnlockMethod
import java.io.IOException
import java.nio.file.Files
import kotlin.test.*

class UnlockPreferenceStoreTest {
    @Test fun `authorized preference survives a new storage instance without changing vault bytes`() = Fixture().use { f ->
        val snapshot = f.binding.snapshotFile.readBytes()
        val envelope = f.binding.envelopeFile.readBytes()
        assertEquals(UnlockMethod.BIOMETRIC, f.storage.preferredUnlockMethod())
        f.authorize()
        f.storage.rememberUnlockMethod(f.session, UnlockMethod.DEVICE_CREDENTIAL)
        assertEquals(UnlockMethod.DEVICE_CREDENTIAL, LocalVaultStorage(f.root).preferredUnlockMethod())
        assertContentEquals(snapshot, f.binding.snapshotFile.readBytes())
        assertContentEquals(envelope, f.binding.envelopeFile.readBytes())
        assertEquals(6L, f.binding.directory.resolve(UnlockPreferenceStore.FILE_NAME).length())
    }

    @Test fun `missing malformed oversized appended and symlink metadata use the compatible default`() = Fixture().use { f ->
        val store = UnlockPreferenceStore(DirectorySync {})
        val file = f.binding.directory.resolve(UnlockPreferenceStore.FILE_NAME)
        for (bad in listOf(byteArrayOf(), byteArrayOf(1), UnlockPreferenceStore.encode(UnlockMethod.DEVICE_CREDENTIAL) + 0, ByteArray(65_536) { 2 }, byteArrayOf(0x50, 0x43, 0x55, 0x50, 1, 9))) {
            file.writeBytes(bad)
            assertEquals(UnlockMethod.BIOMETRIC, store.read(f.binding))
        }
        file.delete()
        val target = f.root.resolve("untrusted-preference").apply { writeBytes(UnlockPreferenceStore.encode(UnlockMethod.DEVICE_CREDENTIAL)) }
        Files.createSymbolicLink(file.toPath(), target.toPath())
        assertEquals(UnlockMethod.BIOMETRIC, store.read(f.binding))
        assertFailsWith<IllegalArgumentException> { store.write(f.binding, UnlockMethod.BIOMETRIC) }
        assertContentEquals(UnlockPreferenceStore.encode(UnlockMethod.DEVICE_CREDENTIAL), target.readBytes())
    }

    @Test fun `unauthorized and revoked sessions cannot remember a preference`() = Fixture().use { f ->
        assertFailsWith<IllegalStateException> { f.storage.rememberUnlockMethod(f.session, UnlockMethod.DEVICE_CREDENTIAL) }
        f.authorize()
        f.session.close()
        assertFailsWith<IllegalStateException> { f.storage.rememberUnlockMethod(f.session, UnlockMethod.DEVICE_CREDENTIAL) }
        assertFalse(f.root.resolve(UnlockPreferenceStore.FILE_NAME).exists())
    }

    @Test fun `staged preference follows only its activated generation even without a completion callback`() = Fixture().use { f ->
        f.authorize()
        f.storage.rememberUnlockMethod(f.session, UnlockMethod.BIOMETRIC)
        val target = f.storage.generations.captureTarget()
        val snapshot = VaultSnapshotCodec.encode(emptyList())
        val stage = f.storage.generations.stage(RestoreGeneration.create(), snapshot, f.session, f.envelope, UnlockMethod.DEVICE_CREDENTIAL)
        assertEquals(UnlockMethod.BIOMETRIC, f.storage.preferredUnlockMethod())
        f.storage.generations.activate(stage, target, true, f.session)
        assertEquals(UnlockMethod.DEVICE_CREDENTIAL, LocalVaultStorage(f.root).preferredUnlockMethod())
        assertEquals(UnlockMethod.BIOMETRIC, UnlockPreferenceStore().read(f.binding))
        // Authorization of the old generation cannot update the newly selected one.
        assertFailsWith<IllegalStateException> { f.storage.rememberUnlockMethod(f.session, UnlockMethod.BIOMETRIC) }
        snapshot.fill(0)
    }

    @Test fun `metadata sync failure is not acknowledged and retry settles durability`() = Fixture().use { f ->
        var fail = true
        var syncs = 0
        val store = UnlockPreferenceStore(DirectorySync { syncs++; if (fail) throw IOException("Synthetic sync failure") })
        assertFailsWith<IOException> { store.write(f.binding, UnlockMethod.DEVICE_CREDENTIAL) }
        // Rename may already have happened; do not assert unchanged old preference.
        assertEquals(UnlockMethod.DEVICE_CREDENTIAL, store.read(f.binding))
        assertFalse(f.root.listFiles()!!.any { it.name.endsWith(".tmp") })
        fail = false
        store.write(f.binding, UnlockMethod.DEVICE_CREDENTIAL)
        assertEquals(2, syncs)
    }

    @Test fun `corrupt selected generation never reads a legacy preference as its own`() {
        Fixture().use { f ->
            f.authorize()
            f.storage.rememberUnlockMethod(f.session, UnlockMethod.DEVICE_CREDENTIAL)
            f.root.resolve(VaultGenerationStorage.POINTER_FILE).writeBytes("invalid selector".encodeToByteArray())
            assertEquals(UnlockMethod.BIOMETRIC, f.storage.preferredUnlockMethod())
            assertFailsWith<IllegalArgumentException> { f.storage.rememberUnlockMethod(f.session, UnlockMethod.BIOMETRIC) }
        }
    }

    private class Fixture : AutoCloseable {
        val root = Files.createTempDirectory("unlock-preference-test").toFile()
        val storage = LocalVaultStorage(root, DirectorySync {})
        val session = VaultSession.open(ByteArray(32) { 4 })
        val binding = storage.activeBinding()
        val envelope = ByteArray(66) { 1 }
        init { storage.initializeNew(session); binding.envelopeFile.writeBytes(envelope) }
        fun authorize() { storage.recordAuthenticatedEnvelope(session, binding, VaultBinding.envelopeDigest(envelope)) }
        override fun close() { session.close(); root.deleteRecursively() }
    }
}
