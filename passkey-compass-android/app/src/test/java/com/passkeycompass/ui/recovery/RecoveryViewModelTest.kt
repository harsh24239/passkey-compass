package com.passkeycompass.ui.recovery

import com.passkeycompass.data.backup.BackupDestination
import com.passkeycompass.data.backup.BackupKitSource
import com.passkeycompass.data.backup.BackupRestoreService
import com.passkeycompass.data.backup.PortableBackupContainer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.test.resetMain
import org.junit.After
import org.junit.Before
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class RecoveryViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    @Before fun setUp() { Dispatchers.setMain(dispatcher) }
    @After fun tearDown() { Dispatchers.resetMain() }

    @Test
    fun `key is displayed only after write verification and is consumed once`() = runTest(dispatcher.scheduler) {
        var writes = 0
        val destination = BackupDestination { _, _, _ -> writes++ }
        val model = RecoveryViewModel(source(), destination, BackupRestoreService(), dispatcher)
        assertNull(model.consumeRecoveryKeyDisplay())
        assertEquals(0, writes)
        model.createKit("content://synthetic/selected-after-unlock")
        runCurrent()
        assertEquals(1, writes)
        assertEquals(RecoveryStep.SHOW_KEY, model.state.value.step)
        val display = checkNotNull(model.consumeRecoveryKeyDisplay())
        assertNull(model.consumeRecoveryKeyDisplay())
        model.confirmRecoveryKeySaved()
        assertNull(model.state.value.recoveryKeyDisplay)
        model.setEnteredRecoveryKey(display)
        model.confirmRecoveryKey()
        runCurrent()
        assertEquals(RecoveryStep.COMPLETE, model.state.value.step)
        assertEquals("", model.state.value.enteredRecoveryKey)
        model.clear()
    }

    @Test
    fun `failed provider readback does not display a key or declare completion`() = runTest(dispatcher.scheduler) {
        val model = RecoveryViewModel(source(), BackupDestination { _, _, _ -> error("Synthetic readback failure") }, BackupRestoreService(), dispatcher)
        model.createKit("synthetic")
        runCurrent()
        assertEquals(RecoveryStep.ERROR, model.state.value.step)
        assertNull(model.consumeRecoveryKeyDisplay())
        assertEquals("", model.state.value.enteredRecoveryKey)
        model.clear()
    }

    @Test
    fun `cancelled ceremony clears buffers and cannot publish a late key`() = runTest(dispatcher.scheduler) {
        lateinit var model: RecoveryViewModel
        var observed: ByteArray? = null
        val destination = BackupDestination { _, bytes, _ -> observed = bytes; model.cancelKitCreation() }
        model = RecoveryViewModel(source(), destination, BackupRestoreService(), dispatcher)
        model.createKit("synthetic")
        runCurrent()
        assertEquals(RecoveryStep.IDLE, model.state.value.step)
        assertTrue(model.state.value.creationCancelled)
        assertNull(model.consumeRecoveryKeyDisplay())
        assertTrue(checkNotNull(observed).all { it == 0.toByte() })
    }

    @Test
    fun `a late cancel action cannot discard an already displayed one-time key`() = runTest(dispatcher.scheduler) {
        val model = RecoveryViewModel(source(), BackupDestination { _, _, _ -> }, BackupRestoreService(), dispatcher)
        model.createKit("synthetic")
        runCurrent()
        assertEquals(RecoveryStep.SHOW_KEY, model.state.value.step)
        model.cancelKitCreation()
        assertEquals(RecoveryStep.SHOW_KEY, model.state.value.step)
        assertTrue(!model.state.value.creationCancelled)
        assertTrue(model.consumeRecoveryKeyDisplay() != null)
        model.clear()
    }

    @Test
    fun `retry after cancellation starts a fresh ceremony without a stale warning`() = runTest(dispatcher.scheduler) {
        lateinit var model: RecoveryViewModel
        var cancelFirst = true
        model = RecoveryViewModel(source(), BackupDestination { _, _, _ ->
            if (cancelFirst) model.cancelKitCreation()
        }, BackupRestoreService(), dispatcher)
        model.createKit("synthetic-first")
        runCurrent()
        assertTrue(model.state.value.creationCancelled)
        cancelFirst = false
        model.createKit("synthetic-second")
        runCurrent()
        assertEquals(RecoveryStep.SHOW_KEY, model.state.value.step)
        assertTrue(!model.state.value.creationCancelled)
        model.clear()
    }

    private fun source() = BackupKitSource { key ->
        PortableBackupContainer.create(byteArrayOf(0x50, 0x43, 0x56, 0x53, 1, 0, 0, 0, 0), key)
    }
}
