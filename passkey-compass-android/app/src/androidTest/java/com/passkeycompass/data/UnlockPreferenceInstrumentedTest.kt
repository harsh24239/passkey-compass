package com.passkeycompass.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.passkeycompass.core.security.session.VaultSession
import com.passkeycompass.data.vault.*
import com.passkeycompass.domain.UnlockMethod
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class UnlockPreferenceInstrumentedTest {
    @Test fun durablePreferenceReopensAndRestoreSelectsItsOwnPreference() {
        val root = File(InstrumentationRegistry.getInstrumentation().targetContext.noBackupFilesDir, "preference-test-${UUID.randomUUID()}")
        check(root.mkdir())
        val session = VaultSession.open(ByteArray(32) { 11 })
        try {
            val storage = LocalVaultStorage(root)
            storage.initializeNew(session)
            val binding = storage.activeBinding()
            val envelope = ByteArray(66) { 1 }
            binding.envelopeFile.writeBytes(envelope) // Synthetic framing; real prompt coverage is separate.
            storage.recordAuthenticatedEnvelope(session, binding, VaultBinding.envelopeDigest(envelope))
            val before = binding.snapshotFile.readBytes()
            storage.rememberUnlockMethod(session, UnlockMethod.DEVICE_CREDENTIAL)
            assertEquals(UnlockMethod.DEVICE_CREDENTIAL, LocalVaultStorage(root).preferredUnlockMethod())
            assertArrayEquals(before, binding.snapshotFile.readBytes())
            val target = storage.generations.captureTarget()
            val snapshot = storage.open(session).exportSnapshotForBackup()
            val stage = storage.generations.stage(RestoreGeneration.create(), snapshot, session, envelope, UnlockMethod.BIOMETRIC)
            assertEquals(UnlockMethod.DEVICE_CREDENTIAL, storage.preferredUnlockMethod())
            storage.generations.activate(stage, target, true, session)
            assertEquals(UnlockMethod.BIOMETRIC, LocalVaultStorage(root).preferredUnlockMethod())
            assertEquals(UnlockMethod.DEVICE_CREDENTIAL, UnlockPreferenceStore().read(binding))
            snapshot.fill(0)
        } finally { session.close(); root.deleteRecursively() }
    }
}
