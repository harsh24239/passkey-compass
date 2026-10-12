package com.passkeycompass.ui.recovery

import com.passkeycompass.core.crypto.RecoveryKeyCodec
import com.passkeycompass.data.backup.BackupInputTooLargeException
import com.passkeycompass.data.backup.BackupRestoreService
import com.passkeycompass.data.backup.BackupSource
import com.passkeycompass.data.backup.BackupVerifier
import com.passkeycompass.data.backup.PortableBackupContainer
import com.passkeycompass.data.backup.VerifiedBackupPreview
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
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class RestoreViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    @Before fun setUp() { Dispatchers.setMain(dispatcher) }
    @After fun tearDown() { Dispatchers.resetMain() }

    @Test
    fun `verification works without a local vault and close clears retained state`() = runTest(dispatcher.scheduler) {
        val key = ByteArray(32) { (it + 1).toByte() }
        val encoded = PortableBackupContainer.create(emptySnapshot(), key)
        val owned = encoded.copyOf()
        val model = RestoreViewModel(BackupSource { _, _ -> owned }, BackupRestoreService(), dispatcher)
        model.selectDocument("content://synthetic/backup")
        runCurrent()
        assertEquals(RestoreStep.ENTER_KEY, model.state.value.step)
        val display = RecoveryKeyCodec.encode(key)
        model.setKey(display)
        assertFalse(model.state.value.toString().contains(display))
        model.verify()
        assertEquals("", model.state.value.enteredKey)
        runCurrent()
        assertEquals(RestoreStep.VERIFIED, model.state.value.step)
        assertEquals(0, model.state.value.preview!!.accountCount)
        model.clear()
        assertNull(model.state.value.preview)
        assertTrue(owned.all { it == 0.toByte() })
        key.fill(0)
    }

    @Test
    fun `wrong key clears input and publishes no partial summary`() = runTest(dispatcher.scheduler) {
        val correct = ByteArray(32) { 9 }
        val encoded = PortableBackupContainer.create(emptySnapshot(), correct)
        val model = RestoreViewModel(BackupSource { _, _ -> encoded.copyOf() }, BackupRestoreService(), dispatcher)
        model.selectDocument("synthetic")
        runCurrent()
        model.setKey(RecoveryKeyCodec.encode(ByteArray(32) { 8 }))
        model.verify()
        runCurrent()
        assertEquals(RestoreProblem.KEY_OR_FILE_MISMATCH, model.state.value.problem)
        assertNull(model.state.value.preview)
        assertEquals("", model.state.value.enteredKey)
        model.retryKey()
        assertEquals(RestoreStep.ENTER_KEY, model.state.value.step)
        model.clear()
        correct.fill(0)
    }

    @Test
    fun `unsupported versions and size violations give distinct errors`() = runTest(dispatcher.scheduler) {
        val key = ByteArray(32) { 3 }
        val futureFile = PortableBackupContainer.create(emptySnapshot(), key).also { it[4] = 9 }
        val model = RestoreViewModel(BackupSource { _, _ -> futureFile.copyOf() }, BackupRestoreService(), dispatcher)
        model.selectDocument("synthetic")
        runCurrent()
        assertEquals(RestoreProblem.UNSUPPORTED_VERSION, model.state.value.problem)
        assertNull(model.state.value.preview)
        val tooLarge = RestoreViewModel(BackupSource { _, _ -> throw BackupInputTooLargeException() }, BackupRestoreService(), dispatcher)
        tooLarge.selectDocument("synthetic")
        runCurrent()
        assertEquals(RestoreProblem.TOO_LARGE, tooLarge.state.value.problem)
        model.clear()
        tooLarge.clear()
        key.fill(0)
    }

    @Test
    fun `malformed key is rejected before invoking the verifier`() = runTest(dispatcher.scheduler) {
        var verificationCalls = 0
        val verifier = object : BackupVerifier {
            override fun inspect(encoded: ByteArray) = Unit
            override fun preview(encoded: ByteArray, recoverySecret: ByteArray): VerifiedBackupPreview {
                verificationCalls++
                return VerifiedBackupPreview(0, emptyList())
            }
        }
        val model = RestoreViewModel(BackupSource { _, _ -> byteArrayOf(1) }, verifier, dispatcher)
        model.selectDocument("synthetic")
        runCurrent()
        model.setKey("invalid synthetic key")
        model.verify()
        runCurrent()
        assertEquals(0, verificationCalls)
        assertEquals(RestoreProblem.INVALID_KEY_ENCODING, model.state.value.problem)
        assertEquals("", model.state.value.enteredKey)
        assertNull(model.state.value.preview)
        model.clear()
    }

    @Test
    fun `background clears entered key and verified summary`() = runTest(dispatcher.scheduler) {
        val model = RestoreViewModel(BackupSource { _, _ -> byteArrayOf(1) }, FakeVerifier(), dispatcher)
        model.selectDocument("synthetic")
        runCurrent()
        val display = RecoveryKeyCodec.encode(ByteArray(32) { 4 })
        model.setKey(display)
        model.onBackground()
        assertEquals("", model.state.value.enteredKey)
        model.setKey(display)
        model.verify()
        runCurrent()
        assertEquals(RestoreStep.VERIFIED, model.state.value.step)
        model.onBackground()
        assertNull(model.state.value.preview)
        assertEquals(RestoreStep.ENTER_KEY, model.state.value.step)
        model.clear()
    }

    @Test
    fun `late provider response cannot revive backgrounded input and returned bytes are cleared`() = runTest(dispatcher.scheduler) {
        lateinit var model: RestoreViewModel
        val returned = byteArrayOf(1, 2, 3)
        model = RestoreViewModel(BackupSource { _, _ -> model.onBackground(); returned }, FakeVerifier(), dispatcher)
        model.selectDocument("synthetic")
        runCurrent()
        assertEquals(RestoreStep.SELECT_FILE, model.state.value.step)
        assertNull(model.state.value.preview)
        assertTrue(returned.all { it == 0.toByte() })
        model.clear()
    }

    @Test
    fun `verification clears decoded recovery bytes even when authentication fails`() = runTest(dispatcher.scheduler) {
        var observed: ByteArray? = null
        val verifier = object : BackupVerifier {
            override fun inspect(encoded: ByteArray) = Unit
            override fun preview(encoded: ByteArray, recoverySecret: ByteArray): VerifiedBackupPreview {
                observed = recoverySecret
                throw PortableBackupContainer.PortableBackupAuthenticationException("Synthetic failure")
            }
        }
        val model = RestoreViewModel(BackupSource { _, _ -> byteArrayOf(1) }, verifier, dispatcher)
        model.selectDocument("synthetic")
        runCurrent()
        model.setKey(RecoveryKeyCodec.encode(ByteArray(32) { 5 }))
        model.verify()
        runCurrent()
        assertTrue(checkNotNull(observed).all { it == 0.toByte() })
        assertNull(model.state.value.preview)
        model.clear()
    }

    @Test
    fun `late verifier cannot publish a summary after background revocation`() = runTest(dispatcher.scheduler) {
        lateinit var model: RestoreViewModel
        val verifier = object : BackupVerifier {
            override fun inspect(encoded: ByteArray) = Unit
            override fun preview(encoded: ByteArray, recoverySecret: ByteArray): VerifiedBackupPreview {
                model.onBackground()
                return VerifiedBackupPreview(1, listOf("Must not be displayed"))
            }
        }
        model = RestoreViewModel(BackupSource { _, _ -> byteArrayOf(1) }, verifier, dispatcher)
        model.selectDocument("synthetic")
        runCurrent()
        model.setKey(RecoveryKeyCodec.encode(ByteArray(32) { 7 }))
        model.verify()
        runCurrent()
        assertEquals(RestoreStep.ENTER_KEY, model.state.value.step)
        assertNull(model.state.value.preview)
        assertEquals("", model.state.value.enteredKey)
        model.clear()
    }

    private class FakeVerifier : BackupVerifier {
        override fun inspect(encoded: ByteArray) = Unit
        override fun preview(encoded: ByteArray, recoverySecret: ByteArray) = VerifiedBackupPreview(1, listOf("Synthetic account"))
    }

    private fun emptySnapshot() = byteArrayOf(0x50, 0x43, 0x56, 0x53, 1, 0, 0, 0, 0)
}
