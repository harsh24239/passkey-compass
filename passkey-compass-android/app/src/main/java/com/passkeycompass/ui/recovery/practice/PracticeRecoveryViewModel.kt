package com.passkeycompass.ui.recovery.practice

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.passkeycompass.core.crypto.RecoveryKeyCodec
import com.passkeycompass.data.backup.BackupRestoreService
import com.passkeycompass.data.backup.BackupVerifier
import com.passkeycompass.data.backup.PortableBackupContainer
import com.passkeycompass.data.backup.VerifiedBackupPreview
import com.passkeycompass.data.backup.practice.SamplePracticeBackup
import com.passkeycompass.data.backup.practice.SamplePracticeKit
import com.passkeycompass.data.backup.practice.SamplePracticeSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class PracticeStep { INTRO, PREPARING, CHOOSE_FILE, ENTER_KEY, VERIFYING, REVIEW, COMPLETE, ERROR }
enum class PracticeProblem { SAMPLE_UNAVAILABLE, INVALID_KEY, KEY_OR_FILE_MISMATCH, VERIFICATION_FAILED }

data class PracticeUiState(
    val step: PracticeStep = PracticeStep.INTRO,
    val sampleKeyDisplay: String? = null,
    val enteredSampleKey: String = "",
    val preview: VerifiedBackupPreview? = null,
    val problem: PracticeProblem? = null,
) {
    val isBusy get() = step == PracticeStep.PREPARING || step == PracticeStep.VERIFYING
    override fun toString() = "PracticeUiState(step=$step, key=<redacted>, input=<redacted>, preview=<redacted>, problem=$problem)"
}

/** Sample-only authorization. No document URI, local session, kit tracker or restorer can be supplied. */
class PracticeRecoveryViewModel(
    private val source: SamplePracticeSource = SamplePracticeBackup(),
    private val verifier: BackupVerifier = BackupRestoreService(),
    private val io: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {
    class Factory : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(PracticeRecoveryViewModel::class.java))
            return PracticeRecoveryViewModel() as T
        }
    }

    private val mutableState = MutableStateFlow(PracticeUiState())
    val state = mutableState.asStateFlow()
    private var kit: SamplePracticeKit? = null
    private var operation: Job? = null
    private var generation = 0L

    fun startPractice() {
        if (state.value.isBusy) return
        clear()
        val attempt = generation
        mutableState.value = PracticeUiState(step = PracticeStep.PREPARING)
        operation = viewModelScope.launch {
            var owned: SamplePracticeKit? = null
            try {
                withContext(io) {
                    coroutineContext.ensureActive()
                    owned = source.createSample()
                    coroutineContext.ensureActive()
                    verifier.inspect(checkNotNull(owned).encryptedBackup)
                    coroutineContext.ensureActive()
                }
                if (generation != attempt) return@launch
                val sample = checkNotNull(owned)
                kit = sample
                owned = null
                mutableState.value = PracticeUiState(step = PracticeStep.CHOOSE_FILE, sampleKeyDisplay = sample.consumeKeyDisplay())
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                if (generation == attempt) mutableState.value = PracticeUiState(step = PracticeStep.ERROR, problem = PracticeProblem.SAMPLE_UNAVAILABLE)
            } finally { owned?.close() }
        }
    }

    fun consumeSampleKeyDisplay(): String? {
        if (state.value.step != PracticeStep.CHOOSE_FILE) return null
        val display = state.value.sampleKeyDisplay
        mutableState.value = state.value.copy(sampleKeyDisplay = null)
        return display
    }

    fun chooseSampleFile() {
        if (state.value.step == PracticeStep.CHOOSE_FILE && kit != null) {
            mutableState.value = PracticeUiState(step = PracticeStep.ENTER_KEY)
        }
    }

    fun setSampleKey(value: String) {
        if (state.value.step == PracticeStep.ENTER_KEY && value.length <= RecoveryKeyCodec.MAX_INPUT_LENGTH) {
            mutableState.value = state.value.copy(enteredSampleKey = value, problem = null)
        }
    }

    fun verifySample() {
        val sample = kit ?: return
        if (state.value.step != PracticeStep.ENTER_KEY || state.value.enteredSampleKey.isBlank()) return
        val entered = state.value.enteredSampleKey
        val attempt = generation
        mutableState.value = PracticeUiState(step = PracticeStep.VERIFYING)
        operation = viewModelScope.launch {
            val workingCopy = sample.encryptedBackup.copyOf()
            try {
                val preview = withContext(io) {
                    coroutineContext.ensureActive()
                    val secret = try { RecoveryKeyCodec.decode(entered) }
                        catch (_: IllegalArgumentException) { throw InvalidSampleKeyException() }
                    try {
                        val result = verifier.preview(workingCopy, secret)
                        coroutineContext.ensureActive()
                        result
                    } finally { secret.fill(0) }
                }
                if (generation == attempt) {
                    kit?.close()
                    kit = null
                    mutableState.value = PracticeUiState(step = PracticeStep.REVIEW, preview = preview)
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                if (generation == attempt) {
                    mutableState.value = PracticeUiState(step = PracticeStep.ENTER_KEY, problem = when (error) {
                        is InvalidSampleKeyException -> PracticeProblem.INVALID_KEY
                        is PortableBackupContainer.PortableBackupAuthenticationException -> PracticeProblem.KEY_OR_FILE_MISMATCH
                        else -> PracticeProblem.VERIFICATION_FAILED
                    })
                }
            } finally { workingCopy.fill(0) }
        }
    }

    fun finishPractice() {
        if (state.value.step == PracticeStep.REVIEW && state.value.preview != null) {
            clear()
            mutableState.value = PracticeUiState(step = PracticeStep.COMPLETE)
        }
    }

    /** Leaving, locking, stopping or recreating the screen aborts the entire sample ceremony. */
    fun clear() {
        generation++
        operation?.cancel()
        operation = null
        kit?.close()
        kit = null
        mutableState.value = PracticeUiState()
    }

    override fun onCleared() { clear() }
    private class InvalidSampleKeyException : IllegalArgumentException()
}
