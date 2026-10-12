package com.passkeycompass.ui.recovery

import com.passkeycompass.core.crypto.RecoveryKeyCodec
import com.passkeycompass.data.backup.BackupRestoreService
import com.passkeycompass.data.backup.BackupRestoreSource
import com.passkeycompass.data.backup.BackupSource
import com.passkeycompass.data.backup.PortableBackupContainer
import com.passkeycompass.data.backup.VerifiedBackupPreview
import com.passkeycompass.data.vault.DirectorySync
import com.passkeycompass.data.vault.VaultGenerationStorage
import com.passkeycompass.domain.UnlockMethod
import com.passkeycompass.security.authentication.DeviceAuthenticator
import com.passkeycompass.security.authentication.DeviceVaultRestorer
import com.passkeycompass.security.authentication.RestoreTarget
import java.io.File
import java.nio.file.Files
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class RestoreActivationViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val directories = mutableListOf<File>()
    private val key = ByteArray(32) { 7 }
    private val display = RecoveryKeyCodec.encode(key)
    private val encoded = PortableBackupContainer.create(byteArrayOf(0x50, 0x43, 0x56, 0x53, 1, 0, 0, 0, 0), key)
    @Before fun setUp() { Dispatchers.setMain(dispatcher) }
    @After fun tearDown() { Dispatchers.resetMain(); directories.forEach { it.deleteRecursively() }; key.fill(0) }

    @Test
    fun `preview does not retain recovery key and restoration uses fresh device authorization`() = runTest(dispatcher.scheduler) {
        val device = device()
        val model = model(device)
        verify(model)
        assertEquals("", model.state.value.enteredKey)
        model.beginRestore()
        assertEquals(RestoreStep.CONFIRM_RESTORE, model.state.value.step)
        assertEquals("", model.state.value.enteredKey)
        model.selectUnlockMethod(UnlockMethod.BIOMETRIC)
        model.setKey(display)
        model.restoreVault()
        model.restoreVault() // Double tap cannot create another device operation.
        runCurrent()
        assertEquals(1, device.calls)
        assertEquals(UnlockMethod.BIOMETRIC, device.method)
        assertEquals(RestoreStep.RESTORED, model.state.value.step)
        assertEquals(0, model.state.value.restoredAccountCount)
        assertNull(model.state.value.preview)
        assertEquals("", model.state.value.enteredKey)
        assertTrue(checkNotNull(device.snapshot).all { it == 0.toByte() })
        device.reply(DeviceVaultRestorer.Result.Failure(DeviceVaultRestorer.Problem.STORAGE))
        assertEquals(RestoreStep.RESTORED, model.state.value.step)
        model.clear()
    }

    @Test
    fun `existing local configuration requires explicit replacement before device prompt`() = runTest(dispatcher.scheduler) {
        val device = device(replacement = true)
        val model = model(device)
        verify(model)
        model.beginRestore()
        model.setKey(display)
        model.restoreVault()
        runCurrent()
        assertEquals(0, device.calls)
        assertEquals(RestoreStep.CONFIRM_RESTORE, model.state.value.step)
        model.confirmReplacement(true)
        model.restoreVault()
        runCurrent()
        assertEquals(1, device.calls)
        assertTrue(device.replacementConfirmed)
        assertEquals(RestoreStep.RESTORED, model.state.value.step)
        model.clear()
    }

    @Test
    fun `wrong re-entered key never passes plaintext to the device restorer`() = runTest(dispatcher.scheduler) {
        val device = device()
        val model = model(device)
        verify(model)
        model.beginRestore()
        model.setKey(RecoveryKeyCodec.encode(ByteArray(32) { 8 }))
        model.restoreVault()
        runCurrent()
        assertEquals(0, device.calls)
        assertNull(device.snapshot)
        assertEquals(RestoreProblem.KEY_OR_FILE_MISMATCH, model.state.value.problem)
        assertNull(model.state.value.preview)
        assertEquals("", model.state.value.enteredKey)
        model.clear()
    }

    @Test
    fun `background before decryption or device prompt cancels without restoring`() = runTest(dispatcher.scheduler) {
        val device = device(replacement = true)
        val model = model(device)
        verify(model)
        model.beginRestore()
        model.confirmReplacement(true)
        model.setKey(display)
        model.restoreVault()
        model.onBackground()
        runCurrent()
        assertEquals(0, device.calls)
        assertEquals(RestoreStep.ENTER_KEY, model.state.value.step)
        assertEquals("", model.state.value.enteredKey)
        assertFalse(model.state.value.replacementConfirmed)
        assertFalse(model.canRestore)
        model.clear()
    }

    @Test
    fun `background cancels the platform operation and a late activation cannot republish state`() = runTest(dispatcher.scheduler) {
        val device = device(wait = true)
        val model = model(device)
        verify(model)
        model.beginRestore()
        model.setKey(display)
        model.restoreVault()
        runCurrent()
        assertEquals(RestoreStep.AUTHORIZING_RESTORE, model.state.value.step)
        model.onBackground()
        assertTrue(device.cancelled)
        assertTrue(checkNotNull(device.snapshot).all { it == 0.toByte() })
        device.reply(DeviceVaultRestorer.Result.Activated)
        assertEquals(RestoreStep.ENTER_KEY, model.state.value.step)
        assertNull(model.state.value.restoredAccountCount)
        assertNull(model.state.value.preview)
        model.clear()
    }

    @Test
    fun `recreation binds a fresh activity restorer and requires a new preview`() = runTest(dispatcher.scheduler) {
        val oldDevice = device()
        val model = model(oldDevice)
        verify(model)
        model.beginRestore()
        model.setKey(display)
        model.onBackground()
        val freshDevice = device()
        model.onStart(freshDevice)
        model.beginRestore()
        assertEquals(RestoreStep.ENTER_KEY, model.state.value.step)
        model.setKey(display)
        model.verify()
        runCurrent()
        model.beginRestore()
        model.setKey(display)
        model.restoreVault()
        runCurrent()
        assertEquals(0, oldDevice.calls)
        assertEquals(1, freshDevice.calls)
        model.clear()
    }

    @Test
    fun `uncertain activation has its own error and never claims success or unchanged selection`() = runTest(dispatcher.scheduler) {
        val device = device(result = DeviceVaultRestorer.Result.Failure(DeviceVaultRestorer.Problem.ACTIVATION_UNCERTAIN))
        val model = model(device)
        verify(model)
        model.beginRestore()
        model.setKey(display)
        model.restoreVault()
        runCurrent()
        assertEquals(RestoreStep.ERROR, model.state.value.step)
        assertEquals(RestoreProblem.ACTIVATION_UNCERTAIN, model.state.value.problem)
        assertNull(model.state.value.restoredAccountCount)
        assertNull(model.state.value.preview)
        model.clear()
    }

    @Test
    fun `late decrypted snapshot after background is wiped without invoking the restorer`() = runTest(dispatcher.scheduler) {
        val service = BackupRestoreService()
        lateinit var model: RestoreViewModel
        var returned: ByteArray? = null
        val backup = object : BackupRestoreSource {
            override fun inspect(encoded: ByteArray) = service.inspect(encoded)
            override fun preview(encoded: ByteArray, recoverySecret: ByteArray): VerifiedBackupPreview = service.preview(encoded, recoverySecret)
            override fun openSnapshot(encoded: ByteArray, recoverySecret: ByteArray): ByteArray {
                val snapshot = service.openSnapshot(encoded, recoverySecret)
                returned = snapshot
                model.onBackground()
                return snapshot
            }
        }
        val device = device()
        model = model(device, backup)
        verify(model)
        model.beginRestore()
        model.setKey(display)
        model.restoreVault()
        runCurrent()
        assertEquals(0, device.calls)
        assertTrue(checkNotNull(returned).all { it == 0.toByte() })
        model.clear()
    }

    private fun model(device: FakeRestorer, backup: BackupRestoreSource = BackupRestoreService()) =
        RestoreViewModel(BackupSource { _, _ -> encoded.copyOf() }, backup, dispatcher, device).also { it.onStart(device) }

    private fun TestScope.verify(model: RestoreViewModel) {
        model.selectDocument("content://synthetic/backup")
        runCurrent()
        model.setKey(display)
        model.verify()
        runCurrent()
        assertEquals(RestoreStep.VERIFIED, model.state.value.step)
    }

    private fun device(replacement: Boolean = false, wait: Boolean = false, result: DeviceVaultRestorer.Result = DeviceVaultRestorer.Result.Activated): FakeRestorer {
        val directory = Files.createTempDirectory("restore-target-test").toFile().also { directories += it }
        val target = RestoreTarget(VaultGenerationStorage(directory, DirectorySync { }).captureTarget(), replacement)
        return FakeRestorer(target, wait, result)
    }

    private class FakeRestorer(private val target: RestoreTarget, private val wait: Boolean, private val result: DeviceVaultRestorer.Result) : DeviceVaultRestorer {
        var calls = 0
        var cancelled = false
        var snapshot: ByteArray? = null
        var method: UnlockMethod? = null
        var replacementConfirmed = false
        private var callback: ((DeviceVaultRestorer.Result) -> Unit)? = null
        override fun captureRestoreTarget() = target
        override fun restore(snapshot: ByteArray, target: RestoreTarget, method: UnlockMethod, replacementConfirmed: Boolean, onResult: (DeviceVaultRestorer.Result) -> Unit): DeviceAuthenticator.Cancellation {
            calls++
            this.snapshot = snapshot
            this.method = method
            this.replacementConfirmed = replacementConfirmed
            callback = onResult
            if (!wait) reply(result)
            return DeviceAuthenticator.Cancellation { cancelled = true; snapshot.fill(0) }
        }
        fun reply(result: DeviceVaultRestorer.Result) { snapshot?.fill(0); callback?.invoke(result) }
    }
}
