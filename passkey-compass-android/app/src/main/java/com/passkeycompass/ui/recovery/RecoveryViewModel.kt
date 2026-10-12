package com.passkeycompass.ui.recovery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.passkeycompass.core.crypto.RecoveryKeyCodec
import com.passkeycompass.data.backup.BackupDestination
import com.passkeycompass.data.backup.BackupKitSource
import com.passkeycompass.data.backup.BackupVerifier
import com.passkeycompass.data.backup.BackupExportReceipt
import com.passkeycompass.data.backup.RecoveryCoverage
import com.passkeycompass.data.backup.RecoveryReadiness
import com.passkeycompass.data.backup.RecoveryKitTracker
import com.passkeycompass.data.backup.RecoveryMetadataException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class RecoveryStep { IDLE, PREPARING, SHOW_KEY, CONFIRM_KEY, COMPLETE, ERROR }

data class RecoveryUiState(
    val step: RecoveryStep = RecoveryStep.IDLE,
    val recoveryKeyDisplay: String? = null,
    val enteredRecoveryKey: String = "",
    val isBusy: Boolean = false,
    val errorMessage: String? = null,
    val readiness: RecoveryReadiness = RecoveryReadiness(),
    val metadataWarning: Boolean = false,
    val creationCancelled: Boolean = false,
) {
    override fun toString(): String = "RecoveryUiState(step=$step, recoveryKeyDisplay=<redacted>, enteredRecoveryKey=<redacted>, isBusy=$isBusy)"
}

/** A kit ceremony starts only AFTER the destination picker and fresh vault authentication. */
class RecoveryViewModel(
    private val source: BackupKitSource,
    private val destination: BackupDestination,
    private val verifier: BackupVerifier,
    private val io: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {
    class Factory(
        private val source: BackupKitSource,
        private val destination: BackupDestination,
        private val verifier: BackupVerifier,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(RecoveryViewModel::class.java))
            return RecoveryViewModel(source, destination, verifier) as T
        }
    }

    private val mutableState = MutableStateFlow(RecoveryUiState())
    val state = mutableState.asStateFlow()
    private var pendingEncryptedBackup: ByteArray? = null
    private var operation: Job? = null
    private var generation = 0L
    private var pendingReceipt: BackupExportReceipt? = null
    private var latestReadiness = RecoveryReadiness()
    private var readinessJob: Job? = null

    fun refreshReadiness() {
        val tracker = source as? RecoveryKitTracker ?: return
        val attempt = generation
        readinessJob?.cancel()
        readinessJob = viewModelScope.launch {
            val readiness = try { withContext(io) { tracker.readiness() } }
                catch (error: CancellationException) { throw error }
                catch (_: Exception) { RecoveryReadiness(RecoveryCoverage.UNAVAILABLE) }
            if (generation == attempt) {
                latestReadiness = readiness
                mutableState.value = state.value.copy(readiness = readiness)
            }
        }
    }

    fun createKit(document: String) {
        clear()
        val attempt = generation
        mutableState.value = RecoveryUiState(step = RecoveryStep.PREPARING, isBusy = true, readiness = latestReadiness)
        operation = viewModelScope.launch {
            var ownedBackup: ByteArray? = null
            var display: String? = null
            var receipt: BackupExportReceipt? = null
            try {
                withContext(io) {
                    val context = coroutineContext
                    val material = RecoveryKeyCodec.generate()
                    try {
                        val secret = material.copySecret()
                        try {
                            val kit = source.createKit(secret)
                            ownedBackup = kit.encryptedBackup
                            receipt = kit.receipt
                            display = material.display
                        } finally {
                            secret.fill(0)
                        }
                    } finally {
                        material.close()
                    }
                    context.ensureActive()
                    destination.writeAndVerify(document, checkNotNull(ownedBackup)) { context.ensureActive() }
                }
                if (generation != attempt) return@launch
                pendingEncryptedBackup = ownedBackup
                pendingReceipt = receipt
                ownedBackup = null
                mutableState.value = RecoveryUiState(step = RecoveryStep.SHOW_KEY, recoveryKeyDisplay = display, readiness = latestReadiness)
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                if (generation == attempt) {
                    mutableState.value = RecoveryUiState(
                        step = RecoveryStep.ERROR,
                        readiness = latestReadiness,
                        errorMessage = "The backup could not be saved and read back correctly. The selected file may be incomplete. Start a new kit with a new file.",
                    )
                }
            } finally {
                ownedBackup?.fill(0)
                display = null
            }
        }
    }

    /** Transfers the display value once; the original is not retained for confirmation. */
    fun consumeRecoveryKeyDisplay(): String? {
        if (state.value.step != RecoveryStep.SHOW_KEY) return null
        val display = state.value.recoveryKeyDisplay
        mutableState.value = state.value.copy(recoveryKeyDisplay = null)
        return display
    }

    fun confirmRecoveryKeySaved() {
        if (state.value.step == RecoveryStep.SHOW_KEY && pendingEncryptedBackup != null) {
            mutableState.value = RecoveryUiState(step = RecoveryStep.CONFIRM_KEY, readiness = latestReadiness)
        }
    }

    fun setEnteredRecoveryKey(value: String) {
        if (state.value.step == RecoveryStep.CONFIRM_KEY && !state.value.isBusy && value.length <= RecoveryKeyCodec.MAX_INPUT_LENGTH) {
            mutableState.value = state.value.copy(enteredRecoveryKey = value, errorMessage = null)
        }
    }

    fun confirmRecoveryKey() {
        val bytes = pendingEncryptedBackup ?: return
        if (state.value.step != RecoveryStep.CONFIRM_KEY || state.value.isBusy || state.value.enteredRecoveryKey.isBlank()) return
        val entered = state.value.enteredRecoveryKey
        val attempt = generation
        val receipt = pendingReceipt
        val tracker = source as? RecoveryKitTracker
        readinessJob?.cancel()
        readinessJob = null
        mutableState.value = RecoveryUiState(step = RecoveryStep.CONFIRM_KEY, isBusy = true, readiness = latestReadiness)
        operation = viewModelScope.launch {
            val workingCopy = bytes.copyOf()
            var metadataWarning = false
            try {
                val readiness = withContext(io) {
                    val context = coroutineContext
                    context.ensureActive()
                    val secret = RecoveryKeyCodec.decode(entered)
                    try {
                        verifier.preview(workingCopy, secret)
                        context.ensureActive()
                        if (tracker != null && receipt != null) {
                            try { tracker.confirmKit(receipt, workingCopy, secret) { context.ensureActive() } } catch (_: RecoveryMetadataException) {
                                metadataWarning = true
                                RecoveryReadiness(RecoveryCoverage.UNAVAILABLE)
                            }
                        } else latestReadiness
                    } finally {
                        secret.fill(0)
                    }
                }
                if (generation == attempt) {
                    pendingEncryptedBackup?.fill(0)
                    pendingEncryptedBackup = null
                    pendingReceipt = null
                    latestReadiness = readiness
                    mutableState.value = RecoveryUiState(step = RecoveryStep.COMPLETE, readiness = readiness, metadataWarning = metadataWarning)
                }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                if (generation == attempt) {
                    mutableState.value = RecoveryUiState(
                        step = RecoveryStep.CONFIRM_KEY,
                        readiness = latestReadiness,
                        errorMessage = "The key may not match this backup, or the file may be damaged. Check your separately stored copy.",
                    )
                }
            } finally {
                workingCopy.fill(0)
            }
        }
    }

    fun cancelKitCreation() {
        if (state.value.step != RecoveryStep.PREPARING) return
        clear()
        mutableState.value = state.value.copy(creationCancelled = true)
    }

    fun clear() {
        generation += 1
        operation?.cancel()
        operation = null
        readinessJob?.cancel()
        readinessJob = null
        pendingReceipt = null
        pendingEncryptedBackup?.fill(0)
        pendingEncryptedBackup = null
        mutableState.value = RecoveryUiState(readiness = latestReadiness)
    }

    override fun onCleared() {
        clear()
    }
}
