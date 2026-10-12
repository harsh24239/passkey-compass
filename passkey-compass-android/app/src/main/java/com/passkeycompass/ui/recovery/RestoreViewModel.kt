package com.passkeycompass.ui.recovery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.passkeycompass.core.crypto.RecoveryKeyCodec
import com.passkeycompass.data.backup.BackupInputTooLargeException
import com.passkeycompass.data.backup.BackupSource
import com.passkeycompass.data.backup.BackupVerifier
import com.passkeycompass.data.backup.BackupRestoreSource
import com.passkeycompass.data.backup.InvalidBackupSnapshotException
import com.passkeycompass.data.backup.PortableBackupContainer
import com.passkeycompass.data.backup.VerifiedBackupPreview
import com.passkeycompass.domain.UnlockMethod
import com.passkeycompass.security.authentication.DeviceAuthenticator
import com.passkeycompass.security.authentication.DeviceVaultRestorer
import com.passkeycompass.security.authentication.RestoreTarget
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class RestoreStep { SELECT_FILE, READING, ENTER_KEY, VERIFYING, VERIFIED, CONFIRM_RESTORE, PREPARING_RESTORE, AUTHORIZING_RESTORE, RESTORED, ERROR }
enum class RestoreProblem {
    CANNOT_READ, TOO_LARGE, INVALID_FILE, UNSUPPORTED_VERSION, UNSUPPORTED_SUITE,
    INVALID_KEY_ENCODING, KEY_OR_FILE_MISMATCH, INVALID_ACCOUNT_DATA, VERIFICATION_FAILED,
    DEVICE_AUTHENTICATION, TARGET_CHANGED, RESTORE_STORAGE, ACTIVATION_UNCERTAIN,
}

data class RestoreUiState(
    val step: RestoreStep = RestoreStep.SELECT_FILE,
    val enteredKey: String = "",
    val preview: VerifiedBackupPreview? = null,
    val problem: RestoreProblem? = null,
    val hasSelectedFile: Boolean = false,
    val requiresReplacement: Boolean = false,
    val replacementConfirmed: Boolean = false,
    val selectedMethod: UnlockMethod = UnlockMethod.DEVICE_CREDENTIAL,
    val restoredAccountCount: Int? = null,
) {
    override fun toString(): String = "RestoreUiState(step=$step, enteredKey=<redacted>, preview=<redacted>, problem=$problem)"
}

/** Backup authorization and a platform restore boundary; never owns a raw local vault key. */
class RestoreViewModel(
    private val source: BackupSource,
    private val verifier: BackupVerifier,
    private val io: CoroutineDispatcher = Dispatchers.IO,
    private var restorer: DeviceVaultRestorer? = null,
) : ViewModel() {
    class Factory(private val source: BackupSource, private val verifier: BackupVerifier, private val restorer: DeviceVaultRestorer? = null) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(RestoreViewModel::class.java))
            return RestoreViewModel(source, verifier, restorer = restorer) as T
        }
    }

    private val mutableState = MutableStateFlow(RestoreUiState())
    val state = mutableState.asStateFlow()
    private var encrypted: ByteArray? = null
    private var operation: Job? = null
    private var generation = 0L
    private var foreground = false
    private var restoreTarget: RestoreTarget? = null
    private var restoreCancellation: DeviceAuthenticator.Cancellation? = null
    val canRestore: Boolean get() = restorer != null && verifier is BackupRestoreSource

    fun onStart(device: DeviceVaultRestorer? = restorer) {
        restorer = device // Rebind after recreation; do not retain a destroyed Activity.
        foreground = true
    }

    fun selectDocument(document: String) {
        clear()
        val attempt = generation
        mutableState.value = RestoreUiState(step = RestoreStep.READING)
        operation = viewModelScope.launch {
            var owned: ByteArray? = null
            try {
                withContext(io) {
                    val context = coroutineContext
                    val bytes = source.read(document) { context.ensureActive() }
                    owned = bytes
                    verifier.inspect(bytes)
                }
                if (generation != attempt) return@launch
                encrypted = owned
                owned = null
                mutableState.value = RestoreUiState(step = RestoreStep.ENTER_KEY, hasSelectedFile = true)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                if (generation == attempt) {
                    mutableState.value = RestoreUiState(step = RestoreStep.ERROR, problem = readProblem(error))
                }
            } finally {
                owned?.fill(0)
            }
        }
    }

    fun setKey(value: String) {
        if (state.value.step !in setOf(RestoreStep.ENTER_KEY, RestoreStep.CONFIRM_RESTORE)) return
        if (value.length <= RecoveryKeyCodec.MAX_INPUT_LENGTH) {
            mutableState.value = state.value.copy(enteredKey = value, problem = null)
        }
    }

    fun verify() {
        val bytes = encrypted ?: return
        if (state.value.step != RestoreStep.ENTER_KEY || state.value.enteredKey.isBlank()) return
        val entered = state.value.enteredKey
        val attempt = generation
        // Remove input from observable state immediately. Temporary strings in
        // the managed runtime cannot be reliably erased; keep the scope short.
        mutableState.value = RestoreUiState(step = RestoreStep.VERIFYING, hasSelectedFile = true)
        operation = viewModelScope.launch {
            val workingCopy = bytes.copyOf()
            try {
                val preview = withContext(io) {
                    val secret = try {
                        RecoveryKeyCodec.decode(entered)
                    } catch (_: IllegalArgumentException) {
                        throw InvalidRecoveryInputException()
                    }
                    try {
                        verifier.preview(workingCopy, secret)
                    } finally {
                        secret.fill(0)
                    }
                }
                if (generation == attempt) {
                    mutableState.value = RestoreUiState(step = RestoreStep.VERIFIED, preview = preview, hasSelectedFile = true)
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                if (generation == attempt) {
                    mutableState.value = RestoreUiState(step = RestoreStep.ERROR, problem = verifyProblem(error), hasSelectedFile = true)
                }
            } finally {
                workingCopy.fill(0)
            }
        }
    }

    fun retryKey() {
        if (encrypted != null && state.value.step == RestoreStep.ERROR) {
            mutableState.value = RestoreUiState(step = RestoreStep.ENTER_KEY, hasSelectedFile = true)
        }
    }

    fun beginRestore() {
        if (!foreground || !canRestore || state.value.step != RestoreStep.VERIFIED) return
        try {
            restoreTarget = checkNotNull(restorer).captureRestoreTarget()
            mutableState.value = state.value.copy(
                step = RestoreStep.CONFIRM_RESTORE,
                enteredKey = "", problem = null,
                requiresReplacement = checkNotNull(restoreTarget).requiresReplacement,
                replacementConfirmed = false,
            )
        } catch (_: Exception) {
            mutableState.value = RestoreUiState(step = RestoreStep.ERROR, problem = RestoreProblem.RESTORE_STORAGE, hasSelectedFile = true)
        }
    }

    fun selectUnlockMethod(method: UnlockMethod) {
        if (state.value.step == RestoreStep.CONFIRM_RESTORE) mutableState.value = state.value.copy(selectedMethod = method)
    }

    fun confirmReplacement(confirmed: Boolean) {
        if (state.value.step == RestoreStep.CONFIRM_RESTORE) mutableState.value = state.value.copy(replacementConfirmed = confirmed)
    }

    fun restoreVault() {
        val target = restoreTarget ?: return
        val device = restorer ?: return
        val backup = verifier as? BackupRestoreSource ?: return
        val bytes = encrypted ?: return
        val current = state.value
        if (!foreground || current.step != RestoreStep.CONFIRM_RESTORE || current.enteredKey.isBlank()) return
        if (target.requiresReplacement && !current.replacementConfirmed) return
        val entered = current.enteredKey
        val count = checkNotNull(current.preview).accountCount
        val attempt = generation
        mutableState.value = RestoreUiState(step = RestoreStep.PREPARING_RESTORE, hasSelectedFile = true, selectedMethod = current.selectedMethod)
        operation = viewModelScope.launch {
            val workingCopy = bytes.copyOf()
            var owned: ByteArray? = null
            try {
                withContext(io) {
                    val secret = try { RecoveryKeyCodec.decode(entered) } catch (_: IllegalArgumentException) { throw InvalidRecoveryInputException() }
                    try { owned = backup.openSnapshot(workingCopy, secret) } finally { secret.fill(0) }
                }
                if (generation != attempt || !foreground) return@launch
                mutableState.value = state.value.copy(step = RestoreStep.AUTHORIZING_RESTORE)
                var terminalHandled = false
                val snapshot = checkNotNull(owned)
                val handle = device.restore(snapshot, target, current.selectedMethod, current.replacementConfirmed) { result ->
                    if (generation != attempt || !foreground || terminalHandled) return@restore
                    terminalHandled = true
                    restoreCancellation = null
                    restoreTarget = null
                    mutableState.value = when (result) {
                        DeviceVaultRestorer.Result.Activated -> {
                            encrypted?.fill(0)
                            encrypted = null
                            RestoreUiState(step = RestoreStep.RESTORED, selectedMethod = current.selectedMethod, restoredAccountCount = count)
                        }
                        is DeviceVaultRestorer.Result.Failure -> RestoreUiState(
                            step = RestoreStep.ERROR, hasSelectedFile = true,
                            problem = when (result.problem) {
                                DeviceVaultRestorer.Problem.AUTHENTICATION -> RestoreProblem.DEVICE_AUTHENTICATION
                                DeviceVaultRestorer.Problem.TARGET_CHANGED -> RestoreProblem.TARGET_CHANGED
                                DeviceVaultRestorer.Problem.STORAGE -> RestoreProblem.RESTORE_STORAGE
                                DeviceVaultRestorer.Problem.ACTIVATION_UNCERTAIN -> RestoreProblem.ACTIVATION_UNCERTAIN
                            },
                        )
                    }
                }
                owned = null // Platform worker now owns and eventually clears plaintext.
                if (generation == attempt && !terminalHandled && foreground) restoreCancellation = handle else handle.cancel()
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                if (generation == attempt) mutableState.value = RestoreUiState(step = RestoreStep.ERROR, problem = verifyProblem(error), hasSelectedFile = true)
            } finally {
                owned?.fill(0)
                workingCopy.fill(0)
            }
        }
    }

    fun onBackground() {
        foreground = false
        generation += 1
        operation?.cancel()
        operation = null
        restoreTarget = null
        val oldCancellation = restoreCancellation
        restoreCancellation = null
        oldCancellation?.cancel()
        restorer = null
        mutableState.value = RestoreUiState(
            step = if (encrypted != null) RestoreStep.ENTER_KEY else RestoreStep.SELECT_FILE,
            hasSelectedFile = encrypted != null,
        )
    }

    fun clear() {
        val wasForeground = foreground
        val device = restorer
        onBackground()
        foreground = wasForeground
        if (wasForeground) restorer = device
        encrypted?.fill(0)
        encrypted = null
        mutableState.value = RestoreUiState()
    }

    override fun onCleared() {
        foreground = false
        clear()
    }

    private class InvalidRecoveryInputException : IllegalArgumentException()

    private fun readProblem(error: Exception): RestoreProblem = when (error) {
        is BackupInputTooLargeException -> RestoreProblem.TOO_LARGE
        is PortableBackupContainer.UnsupportedVersionException -> RestoreProblem.UNSUPPORTED_VERSION
        is PortableBackupContainer.UnsupportedSuiteException -> RestoreProblem.UNSUPPORTED_SUITE
        is IllegalArgumentException -> RestoreProblem.INVALID_FILE
        else -> RestoreProblem.CANNOT_READ
    }

    private fun verifyProblem(error: Exception): RestoreProblem = when (error) {
        is InvalidRecoveryInputException -> RestoreProblem.INVALID_KEY_ENCODING
        is PortableBackupContainer.PortableBackupAuthenticationException -> RestoreProblem.KEY_OR_FILE_MISMATCH
        is InvalidBackupSnapshotException -> RestoreProblem.INVALID_ACCOUNT_DATA
        else -> RestoreProblem.VERIFICATION_FAILED
    }
}
