package com.passkeycompass.ui.recovery

import com.passkeycompass.core.crypto.RecoveryKeyCodec
import com.passkeycompass.core.security.session.VaultSession
import com.passkeycompass.data.backup.BackupDestination
import com.passkeycompass.data.backup.BackupRestoreService
import com.passkeycompass.data.backup.BackupVerifier
import com.passkeycompass.data.backup.PortableBackupService
import com.passkeycompass.data.backup.RecoveryCoverage
import com.passkeycompass.data.backup.RecoveryMetadataStore
import com.passkeycompass.data.vault.DirectorySync
import com.passkeycompass.data.vault.EncryptedVaultRepository
import java.io.IOException
import java.nio.file.Files
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.test.resetMain
import org.junit.Before
import org.junit.After
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class RecoveryReadinessViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    @Before fun setup() { Dispatchers.setMain(dispatcher) }
    @After fun teardown() { Dispatchers.resetMain() }

    @Test
    fun `readback alone is not ready and successful confirmation records current coverage`() = runTest(dispatcher.scheduler) {
        Fixture().use { f ->
            val model = RecoveryViewModel(f.source, BackupDestination { _, _, _ -> }, BackupRestoreService(), dispatcher)
            model.createKit("synthetic")
            runCurrent()
            assertEquals(RecoveryCoverage.NOT_CHECKED, f.source.readiness().coverage)
            val key = model.consumeRecoveryKeyDisplay()!!
            model.confirmRecoveryKeySaved()
            model.setEnteredRecoveryKey(key)
            model.confirmRecoveryKey()
            runCurrent()
            assertEquals(RecoveryStep.COMPLETE, model.state.value.step)
            assertEquals(RecoveryCoverage.CURRENT, model.state.value.readiness.coverage)
            assertEquals("", model.state.value.enteredRecoveryKey)
            model.clear()
        }
    }

    @Test
    fun `metadata failure keeps the verified kit complete but never publishes ready`() = runTest(dispatcher.scheduler) {
        Fixture(failMetadata = true).use { f ->
            val model = RecoveryViewModel(f.source, BackupDestination { _, _, _ -> }, BackupRestoreService(), dispatcher)
            model.createKit("synthetic")
            runCurrent()
            val key = model.consumeRecoveryKeyDisplay()!!
            model.confirmRecoveryKeySaved()
            model.setEnteredRecoveryKey(key)
            model.confirmRecoveryKey()
            runCurrent()
            assertEquals(RecoveryStep.COMPLETE, model.state.value.step)
            assertTrue(model.state.value.metadataWarning)
            assertEquals(RecoveryCoverage.UNAVAILABLE, model.state.value.readiness.coverage)
            assertEquals(RecoveryCoverage.NOT_CHECKED, f.source.readiness().coverage)
            model.clear()
        }
    }

    @Test
    fun `failed destination or wrong confirmation key never records a ready kit`() = runTest(dispatcher.scheduler) {
        Fixture().use { f ->
            val failed = RecoveryViewModel(f.source, BackupDestination { _, _, _ -> throw IOException() }, BackupRestoreService(), dispatcher)
            failed.createKit("synthetic")
            runCurrent()
            assertEquals(RecoveryCoverage.NOT_CHECKED, f.source.readiness().coverage)
            failed.clear()
            val wrong = RecoveryViewModel(f.source, BackupDestination { _, _, _ -> }, BackupRestoreService(), dispatcher)
            wrong.createKit("synthetic")
            runCurrent()
            wrong.consumeRecoveryKeyDisplay()
            wrong.confirmRecoveryKeySaved()
            wrong.setEnteredRecoveryKey(RecoveryKeyCodec.encode(ByteArray(32) { 3 }))
            wrong.confirmRecoveryKey()
            runCurrent()
            assertEquals(RecoveryStep.CONFIRM_KEY, wrong.state.value.step)
            assertEquals(RecoveryCoverage.NOT_CHECKED, f.source.readiness().coverage)
            wrong.clear()
        }
    }

    @Test
    fun `cancellation during synchronous verification cannot record a checked kit`() = runTest(dispatcher.scheduler) {
        Fixture().use { f ->
            lateinit var model: RecoveryViewModel
            val verifier = object : BackupVerifier {
                private val delegate = BackupRestoreService()
                override fun inspect(encoded: ByteArray) = delegate.inspect(encoded)
                override fun preview(encoded: ByteArray, recoverySecret: ByteArray) =
                    delegate.preview(encoded, recoverySecret).also { model.clear() }
            }
            model = RecoveryViewModel(f.source, BackupDestination { _, _, _ -> }, verifier, dispatcher)
            model.createKit("synthetic")
            runCurrent()
            val key = model.consumeRecoveryKeyDisplay()!!
            model.confirmRecoveryKeySaved()
            model.setEnteredRecoveryKey(key)
            model.confirmRecoveryKey()
            runCurrent()
            assertEquals(RecoveryStep.IDLE, model.state.value.step)
            assertEquals("", model.state.value.enteredRecoveryKey)
            assertEquals(RecoveryCoverage.NOT_CHECKED, f.source.readiness().coverage)
        }
    }

    private class Fixture(failMetadata: Boolean = false) : AutoCloseable {
        val directory = Files.createTempDirectory("recovery-readiness-vm-test").toFile()
        val session = VaultSession.open(ByteArray(32) { 7 })
        val repository = EncryptedVaultRepository.createNew(directory.resolve("vault.snapshot.v1"), session, directorySync = DirectorySync { })
        val metadata = RecoveryMetadataStore(repository, DirectorySync { }, beforePublish = { if (failMetadata) throw IOException("Synthetic metadata failure") })
        val source = PortableBackupService(repository, metadata)
        override fun close() { session.close(); directory.deleteRecursively() }
    }
}
