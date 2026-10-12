package com.passkeycompass.ui.recovery.practice

import androidx.lifecycle.ViewModelStore
import com.passkeycompass.core.crypto.RecoveryKeyCodec
import com.passkeycompass.core.security.session.VaultSession
import com.passkeycompass.data.backup.BackupRestoreService
import com.passkeycompass.data.backup.BackupVerifier
import com.passkeycompass.data.backup.PortableBackupService
import com.passkeycompass.data.backup.RecoveryCoverage
import com.passkeycompass.data.backup.RecoveryMetadataStore
import com.passkeycompass.data.backup.VerifiedBackupPreview
import com.passkeycompass.data.backup.practice.SamplePracticeBackup
import com.passkeycompass.data.backup.practice.SamplePracticeKit
import com.passkeycompass.data.backup.practice.SamplePracticeSource
import com.passkeycompass.data.vault.DirectorySync
import com.passkeycompass.data.vault.EncryptedVaultRepository
import com.passkeycompass.domain.vault.VaultEntry
import com.passkeycompass.domain.vault.VaultEntryId
import java.nio.file.Files
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class PracticeRecoveryViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    @Before fun setup() { Dispatchers.setMain(dispatcher) }
    @After fun teardown() { Dispatchers.resetMain() }

    @Test
    fun `sample needs file selection and matching key and repeated taps cannot skip authentication`() = runTest(dispatcher.scheduler) {
        var creations = 0
        var verifications = 0
        lateinit var sample: SamplePracticeKit
        val source = SamplePracticeSource { creations++; SamplePracticeBackup().createSample().also { sample = it } }
        val verifier = object : BackupVerifier {
            private val delegate = BackupRestoreService()
            override fun inspect(encoded: ByteArray) = delegate.inspect(encoded)
            override fun preview(encoded: ByteArray, recoverySecret: ByteArray): VerifiedBackupPreview {
                verifications++
                return delegate.preview(encoded, recoverySecret)
            }
        }
        val model = PracticeRecoveryViewModel(source, verifier, dispatcher)
        model.finishPractice()
        model.verifySample()
        assertEquals(PracticeStep.INTRO, model.state.value.step)
        model.startPractice()
        model.startPractice()
        runCurrent()
        assertEquals(1, creations)
        val display = model.consumeSampleKeyDisplay()!!
        assertNull(model.consumeSampleKeyDisplay())
        model.setSampleKey(display)
        model.verifySample()
        assertEquals(PracticeStep.CHOOSE_FILE, model.state.value.step)
        assertEquals(0, verifications)
        model.chooseSampleFile()
        model.verifySample()
        assertEquals(PracticeStep.ENTER_KEY, model.state.value.step)
        model.setSampleKey(display)
        assertFalse(model.state.value.toString().contains(display))
        model.verifySample()
        model.verifySample()
        model.finishPractice()
        assertEquals(PracticeStep.VERIFYING, model.state.value.step)
        assertEquals("", model.state.value.enteredSampleKey)
        runCurrent()
        assertEquals(1, verifications)
        assertEquals(PracticeStep.REVIEW, model.state.value.step)
        assertEquals(listOf("Sample mail", "Sample shopping"), model.state.value.preview!!.titles)
        assertTrue(sample.encryptedBackup.all { it == 0.toByte() })
        model.finishPractice()
        assertEquals(PracticeStep.COMPLETE, model.state.value.step)
        assertNull(model.state.value.preview)
        assertNull(model.state.value.sampleKeyDisplay)
        model.clear()
    }

    @Test
    fun `wrong matching-format key shows no accounts and cleared input can be retried`() = runTest(dispatcher.scheduler) {
        val model = PracticeRecoveryViewModel(io = dispatcher)
        model.startPractice()
        runCurrent()
        val correct = model.consumeSampleKeyDisplay()!!
        model.chooseSampleFile()
        val wrongSecret = ByteArray(32) { 3 }
        try { model.setSampleKey(RecoveryKeyCodec.encode(wrongSecret)) } finally { wrongSecret.fill(0) }
        model.verifySample()
        runCurrent()
        assertEquals(PracticeStep.ENTER_KEY, model.state.value.step)
        assertEquals(PracticeProblem.KEY_OR_FILE_MISMATCH, model.state.value.problem)
        assertNull(model.state.value.preview)
        assertEquals("", model.state.value.enteredSampleKey)
        model.setSampleKey(correct)
        model.verifySample()
        runCurrent()
        assertEquals(PracticeStep.REVIEW, model.state.value.step)
        model.clear()
    }

    @Test
    fun `malformed and oversized key input cannot reach sample authentication`() = runTest(dispatcher.scheduler) {
        var calls = 0
        val verifier = object : BackupVerifier {
            override fun inspect(encoded: ByteArray) = BackupRestoreService().inspect(encoded)
            override fun preview(encoded: ByteArray, recoverySecret: ByteArray): VerifiedBackupPreview {
                calls++
                error("Must not run for malformed input")
            }
        }
        val model = PracticeRecoveryViewModel(verifier = verifier, io = dispatcher)
        model.startPractice()
        runCurrent()
        model.consumeSampleKeyDisplay()
        model.chooseSampleFile()
        model.setSampleKey("X".repeat(RecoveryKeyCodec.MAX_INPUT_LENGTH + 1))
        assertEquals("", model.state.value.enteredSampleKey)
        model.setSampleKey("invalid sample key")
        model.verifySample()
        runCurrent()
        assertEquals(0, calls)
        assertEquals(PracticeProblem.INVALID_KEY, model.state.value.problem)
        assertEquals("", model.state.value.enteredSampleKey)
        assertNull(model.state.value.preview)
        model.clear()
    }

    @Test
    fun `bad framing prevents key display and crypto failure prevents partial sample preview`() = runTest(dispatcher.scheduler) {
        var owned: SamplePracticeKit? = null
        val source = SamplePracticeSource {
            SamplePracticeBackup().createSample().also { kit -> owned = kit; kit.encryptedBackup[0] = 0 }
        }
        val invalid = PracticeRecoveryViewModel(source, io = dispatcher)
        invalid.startPractice()
        runCurrent()
        assertEquals(PracticeStep.ERROR, invalid.state.value.step)
        assertNull(invalid.consumeSampleKeyDisplay())
        assertTrue(owned!!.encryptedBackup.all { it == 0.toByte() })
        val damagedSource = SamplePracticeSource {
            SamplePracticeBackup().createSample().also { kit ->
                val bytes = kit.encryptedBackup
                bytes[bytes.lastIndex] = (bytes.last().toInt() xor 1).toByte()
            }
        }
        val damaged = PracticeRecoveryViewModel(damagedSource, io = dispatcher)
        damaged.startPractice()
        runCurrent()
        val display = damaged.consumeSampleKeyDisplay()!!
        damaged.chooseSampleFile()
        damaged.setSampleKey(display)
        damaged.verifySample()
        runCurrent()
        assertEquals(PracticeProblem.KEY_OR_FILE_MISMATCH, damaged.state.value.problem)
        assertNull(damaged.state.value.preview)
        invalid.clear()
        damaged.clear()
    }

    @Test
    fun `late sample creation after cancellation cannot publish a key and clears returned ownership`() = runTest(dispatcher.scheduler) {
        lateinit var model: PracticeRecoveryViewModel
        lateinit var returned: SamplePracticeKit
        val source = SamplePracticeSource {
            SamplePracticeBackup().createSample().also { returned = it; model.clear() }
        }
        model = PracticeRecoveryViewModel(source, io = dispatcher)
        model.startPractice()
        runCurrent()
        assertEquals(PracticeStep.INTRO, model.state.value.step)
        assertNull(model.consumeSampleKeyDisplay())
        assertNull(returned.consumeKeyDisplay())
        assertTrue(returned.encryptedBackup.all { it == 0.toByte() })
    }

    @Test
    fun `late verification after leaving clears key copies and cannot revive account preview`() = runTest(dispatcher.scheduler) {
        lateinit var model: PracticeRecoveryViewModel
        var observedKey: ByteArray? = null
        var observedBackup: ByteArray? = null
        val verifier = object : BackupVerifier {
            private val delegate = BackupRestoreService()
            override fun inspect(encoded: ByteArray) = delegate.inspect(encoded)
            override fun preview(encoded: ByteArray, recoverySecret: ByteArray): VerifiedBackupPreview {
                observedKey = recoverySecret
                observedBackup = encoded
                return delegate.preview(encoded, recoverySecret).also { model.clear() }
            }
        }
        model = PracticeRecoveryViewModel(verifier = verifier, io = dispatcher)
        model.startPractice()
        runCurrent()
        val key = model.consumeSampleKeyDisplay()!!
        model.chooseSampleFile()
        model.setSampleKey(key)
        model.verifySample()
        runCurrent()
        assertEquals(PracticeStep.INTRO, model.state.value.step)
        assertNull(model.state.value.preview)
        assertEquals("", model.state.value.enteredSampleKey)
        assertTrue(observedKey!!.all { it == 0.toByte() })
        assertTrue(observedBackup!!.all { it == 0.toByte() })
    }

    @Test
    fun `clearing the navigation ViewModel store aborts sample state and clears owned ciphertext`() = runTest(dispatcher.scheduler) {
        lateinit var sample: SamplePracticeKit
        val source = SamplePracticeSource { SamplePracticeBackup().createSample().also { sample = it } }
        val model = PracticeRecoveryViewModel(source, io = dispatcher)
        val store = ViewModelStore().apply { put("practice", model) }
        model.startPractice()
        runCurrent()
        val display = model.consumeSampleKeyDisplay()!!
        model.chooseSampleFile()
        model.setSampleKey(display)
        store.clear()
        runCurrent()
        assertEquals(PracticeStep.INTRO, model.state.value.step)
        assertEquals("", model.state.value.enteredSampleKey)
        assertNull(model.state.value.preview)
        assertTrue(sample.encryptedBackup.all { it == 0.toByte() })
    }

    @Test
    fun `recreated practice starts empty and does not inherit a prior key or completion`() = runTest(dispatcher.scheduler) {
        val original = PracticeRecoveryViewModel(io = dispatcher)
        original.startPractice()
        runCurrent()
        val display = original.consumeSampleKeyDisplay()!!
        original.chooseSampleFile()
        original.setSampleKey(display)
        original.clear()
        val recreated = PracticeRecoveryViewModel(io = dispatcher)
        assertEquals(PracticeStep.INTRO, recreated.state.value.step)
        assertEquals("", recreated.state.value.enteredSampleKey)
        assertNull(recreated.consumeSampleKeyDisplay())
        recreated.finishPractice()
        assertEquals(PracticeStep.INTRO, recreated.state.value.step)
        recreated.clear()
    }

    @Test
    fun `practice success failure and cancellation do not mutate vault files or actual kit readiness`() = runTest(dispatcher.scheduler) {
        val root = Files.createTempDirectory("practice-vault-isolation-test").toFile()
        val session = VaultSession.open(ByteArray(32) { 7 })
        val realKitTestSecret = ByteArray(32) { 8 }
        try {
            val entry = VaultEntry(VaultEntryId("synthetic-vault-entry"), "Synthetic vault account", "fake-vault-user",
                "synthetic-vault-password", "synthetic vault note", 1_000, 1_000)
            val repository = EncryptedVaultRepository.createNew(root.resolve("vault.snapshot.v1"), session, listOf(entry), DirectorySync { })
            val metadata = RecoveryMetadataStore(repository, DirectorySync { })
            val realKit = PortableBackupService(repository, metadata).createKit(realKitTestSecret)
            PortableBackupService(repository, metadata).confirmKit(realKit.receipt!!, realKit.encryptedBackup, realKitTestSecret)
            val before = root.listFiles()!!.associate { it.name to it.readBytes() }
            val checked = metadata.readiness()
            assertEquals(RecoveryCoverage.CURRENT, checked.coverage)
            val model = PracticeRecoveryViewModel(io = dispatcher)
            model.startPractice()
            runCurrent()
            val sampleKey = model.consumeSampleKeyDisplay()!!
            model.chooseSampleFile()
            model.setSampleKey("invalid sample key")
            model.verifySample()
            runCurrent()
            assertNull(model.state.value.preview)
            model.setSampleKey(sampleKey)
            model.verifySample()
            runCurrent()
            assertFalse(model.state.value.preview!!.titles.contains(entry.title))
            model.finishPractice()
            assertEquals(PracticeStep.COMPLETE, model.state.value.step)
            model.startPractice()
            runCurrent()
            model.clear()
            assertEquals(checked, metadata.readiness())
            assertEquals(before.keys, root.listFiles()!!.map { it.name }.toSet())
            before.forEach { (name, bytes) -> assertContentEquals(bytes, root.resolve(name).readBytes()) }
            assertEquals(entry, repository.get(entry.id))
        } finally { realKitTestSecret.fill(0); session.close(); root.deleteRecursively() }
    }
}
