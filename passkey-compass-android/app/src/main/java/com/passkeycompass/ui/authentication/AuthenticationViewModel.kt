package com.passkeycompass.ui.authentication

import androidx.annotation.MainThread
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.passkeycompass.core.security.session.VaultSession
import com.passkeycompass.domain.AutoLockTimeout
import com.passkeycompass.domain.UnlockMethod
import com.passkeycompass.domain.VaultAccessState
import com.passkeycompass.security.authentication.DeviceAuthenticator
import java.util.UUID
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import android.os.SystemClock

enum class AuthenticationScreen { WELCOME, SETUP, LOCKED, UNLOCKED, CHANGE_UNLOCK, RECOVERY_REQUIRED }

fun interface MonotonicClock {
    fun nowMillis(): Long
}

data class AuthenticationUiState(
    val screen: AuthenticationScreen,
    val selectedMethod: UnlockMethod = UnlockMethod.BIOMETRIC,
    val preferredMethod: UnlockMethod = UnlockMethod.BIOMETRIC,
    val isAuthenticating: Boolean = false,
    val isErasing: Boolean = false,
    val errorMessage: String? = null,
    // Navigation identity only; not a key, credential, or data-session authorization.
    val navigationSession: String? = null,
    val openSettings: Boolean = false,
    val autoLockTimeout: AutoLockTimeout = AutoLockTimeout.default,
    val preferenceNotice: String? = null,
)

/**
 * Authentication gate owning the authorized, in-memory vault session.
 * Nothing is stored in SavedStateHandle: a new instance always requires fresh authentication.
 * Calls and platform callbacks are serialized on the main thread.
 */
@MainThread
class AuthenticationViewModel(
    initialAccess: VaultAccessState,
    initialAutoLockTimeout: AutoLockTimeout = AutoLockTimeout.default,
    private val onAutoLockTimeoutChanged: (AutoLockTimeout) -> Unit = {},
    private val clock: MonotonicClock = MonotonicClock { 0L },
    private val autoLockMonitoringEnabled: Boolean = false,
    initialPreferredMethod: UnlockMethod = UnlockMethod.BIOMETRIC,
) : ViewModel() {
    class Factory(
        private val initialAccess: VaultAccessState,
        private val initialAutoLockTimeout: AutoLockTimeout = AutoLockTimeout.default,
        private val onAutoLockTimeoutChanged: (AutoLockTimeout) -> Unit = {},
        private val clock: MonotonicClock = MonotonicClock { SystemClock.elapsedRealtime() },
        private val autoLockMonitoringEnabled: Boolean = true,
        private val initialPreferredMethod: UnlockMethod = UnlockMethod.BIOMETRIC,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(AuthenticationViewModel::class.java))
            return AuthenticationViewModel(
                initialAccess = initialAccess,
                initialAutoLockTimeout = initialAutoLockTimeout,
                onAutoLockTimeoutChanged = onAutoLockTimeoutChanged,
                clock = clock,
                autoLockMonitoringEnabled = autoLockMonitoringEnabled,
                initialPreferredMethod = initialPreferredMethod,
            ) as T
        }
    }
    private var configured = initialAccess != VaultAccessState.NotConfigured
    private var foreground = false
    private var nextAttempt = 0L
    private var activeAttempt: Long? = null
    private var cancellation: DeviceAuthenticator.Cancellation? = null
    private var activeVaultSession: VaultSession? = null
    private var lastInteractionMillis = clock.nowMillis()
    private var autoLockJob: Job? = null
    private val mutableState = MutableStateFlow(
        AuthenticationUiState(
            screen = when (initialAccess) {
                VaultAccessState.NotConfigured -> AuthenticationScreen.WELCOME
                VaultAccessState.RecoveryRequired -> AuthenticationScreen.RECOVERY_REQUIRED
                else -> AuthenticationScreen.LOCKED // Never trust an externally supplied Unlocked state.
            },
            autoLockTimeout = initialAutoLockTimeout,
            selectedMethod = initialPreferredMethod,
            preferredMethod = initialPreferredMethod,
        ),
    )
    val state = mutableState.asStateFlow()

    /**
     * Returns the in-memory authorization boundary for the current unlocked
     * graph. It is never placed in UI state, saved state, or navigation args.
     */
    fun activeSessionOrNull(): VaultSession? =
        activeVaultSession?.takeIf { state.value.screen == AuthenticationScreen.UNLOCKED && !it.isClosed }

    fun onStart() {
        foreground = true
        lastInteractionMillis = clock.nowMillis()
        startAutoLockMonitor()
    }

    /** Reconcile durable selection after restore/background commit; never grants access. */
    fun refreshAccess(access: VaultAccessState, preferredMethod: UnlockMethod? = null) {
        if (activeVaultSession != null || activeAttempt != null) return
        if (state.value.screen in setOf(AuthenticationScreen.SETUP, AuthenticationScreen.CHANGE_UNLOCK)) return
        configured = access != VaultAccessState.NotConfigured
        mutableState.value = state.value.copy(
            screen = when (access) {
                VaultAccessState.NotConfigured -> AuthenticationScreen.WELCOME
                VaultAccessState.RecoveryRequired -> AuthenticationScreen.RECOVERY_REQUIRED
                else -> AuthenticationScreen.LOCKED
            },
            navigationSession = null, isAuthenticating = false, errorMessage = null,
            selectedMethod = preferredMethod ?: state.value.preferredMethod,
            preferredMethod = preferredMethod ?: state.value.preferredMethod,
            preferenceNotice = null,
        )
    }

    fun onVaultRestored(method: UnlockMethod) {
        lock()
        configured = true
        mutableState.value = state.value.copy(
            screen = AuthenticationScreen.LOCKED, selectedMethod = method, preferredMethod = method,
        )
    }

    fun onStop() {
        foreground = false
        autoLockJob?.cancel()
        autoLockJob = null
        lock()
    }

    fun onUserInteraction() {
        if (foreground) lastInteractionMillis = clock.nowMillis()
    }

    fun setAutoLockTimeout(timeout: AutoLockTimeout) {
        mutableState.update { it.copy(autoLockTimeout = timeout) }
        onAutoLockTimeoutChanged(timeout)
        lastInteractionMillis = clock.nowMillis()
    }

    fun continueSetup() {
        if (state.value.screen == AuthenticationScreen.WELCOME) {
            mutableState.value = state.value.copy(screen = AuthenticationScreen.SETUP)
        }
    }

    fun changeUnlockMethod() {
        if (state.value.screen == AuthenticationScreen.UNLOCKED) {
            mutableState.value = state.value.copy(
                screen = AuthenticationScreen.CHANGE_UNLOCK,
                selectedMethod = state.value.preferredMethod,
                errorMessage = null,
            )
        }
    }

    fun selectMethod(method: UnlockMethod) {
        if (activeAttempt == null && state.value.screen in authenticationScreens) {
            mutableState.value = state.value.copy(selectedMethod = method, errorMessage = null)
        }
    }

    fun back() {
        val screen = state.value.screen
        invalidateAttempt()
        mutableState.value = when (screen) {
            AuthenticationScreen.SETUP -> state.value.copy(
                screen = AuthenticationScreen.WELCOME, isAuthenticating = false, errorMessage = null,
            )
            AuthenticationScreen.CHANGE_UNLOCK -> state.value.copy(
                screen = AuthenticationScreen.UNLOCKED, selectedMethod = state.value.preferredMethod,
                isAuthenticating = false, errorMessage = null, openSettings = true,
            )
            else -> state.value.copy(isAuthenticating = false, errorMessage = null)
        }
    }

    fun lock() {
        // Invalidate before cancelling: platform cancellation can synchronously call back.
        invalidateAttempt()
        autoLockJob?.cancel()
        autoLockJob = null
        activeVaultSession?.close()
        activeVaultSession = null
        mutableState.value = state.value.copy(
            screen = when {
                state.value.screen == AuthenticationScreen.RECOVERY_REQUIRED -> AuthenticationScreen.RECOVERY_REQUIRED
                configured -> AuthenticationScreen.LOCKED
                else -> AuthenticationScreen.WELCOME
            },
            selectedMethod = state.value.preferredMethod,
            isAuthenticating = false,
            errorMessage = null,
            navigationSession = null,
            openSettings = false,
        )
    }

    fun authenticate(authenticator: DeviceAuthenticator) {
        if (!foreground || activeAttempt != null || state.value.screen !in authenticationScreens) return
        val attempt = ++nextAttempt
        val screen = state.value.screen
        val method = state.value.selectedMethod
        activeAttempt = attempt
        mutableState.value = state.value.copy(isAuthenticating = true, errorMessage = null)
        val operation = when {
            !configured -> DeviceAuthenticator.Operation.SETUP
            screen == AuthenticationScreen.CHANGE_UNLOCK -> DeviceAuthenticator.Operation.CHANGE_PREFERENCE
            else -> DeviceAuthenticator.Operation.UNLOCK
        }
        val handle = authenticator.authenticate(method, operation) { result ->
            if (activeAttempt != attempt || !foreground) {
                if (result is DeviceAuthenticator.Result.Success && result.session !== activeVaultSession) {
                    result.session.close()
                }
                return@authenticate
            }
            activeAttempt = null // Each terminal result is consumed exactly once.
            cancellation = null
            mutableState.value = when (result) {
                is DeviceAuthenticator.Result.Success -> {
                    activeVaultSession?.close()
                    activeVaultSession = result.session
                    configured = true
                    lastInteractionMillis = clock.nowMillis()
                    startAutoLockMonitor()
                    state.value.copy(
                        screen = AuthenticationScreen.UNLOCKED,
                        preferredMethod = if (operation == DeviceAuthenticator.Operation.UNLOCK) state.value.preferredMethod else method,
                        isAuthenticating = false,
                        errorMessage = null,
                        navigationSession = UUID.randomUUID().toString(),
                        openSettings = screen == AuthenticationScreen.CHANGE_UNLOCK || !result.preferenceRemembered,
                        preferenceNotice = if (result.preferenceRemembered) null else "Vault unlocked, but the preferred prompt could not be confirmed as saved. Check it after restarting and try changing it again in Settings.",
                    )
                }
                is DeviceAuthenticator.Result.Failure -> {
                    if (result.recoveryRequired) {
                        activeVaultSession?.close()
                        activeVaultSession = null
                    }
                    state.value.copy(
                        screen = if (result.recoveryRequired) AuthenticationScreen.RECOVERY_REQUIRED else screen,
                        isAuthenticating = false,
                        errorMessage = result.message,
                        navigationSession = if (result.recoveryRequired) null else state.value.navigationSession,
                    )
                }
            }
        }
        if (activeAttempt == attempt) cancellation = handle else handle.cancel()
    }

    /** Freshly authenticates, closes the active session, then erases local state off the UI thread. */
    fun authenticateForErase(authenticator: DeviceAuthenticator, eraseLocalState: suspend () -> Unit) {
        if (!foreground || activeAttempt != null || state.value.screen != AuthenticationScreen.UNLOCKED || state.value.isErasing) return
        val attempt = ++nextAttempt
        val method = state.value.selectedMethod
        activeAttempt = attempt
        mutableState.value = state.value.copy(isAuthenticating = true, errorMessage = null)
        val handle = authenticator.authenticate(method, DeviceAuthenticator.Operation.ERASE) { result ->
            if (activeAttempt != attempt || !foreground) {
                if (result is DeviceAuthenticator.Result.Success) result.session.close()
                return@authenticate
            }
            activeAttempt = null
            cancellation = null
            when (result) {
                is DeviceAuthenticator.Result.Success -> {
                    result.session.close()
                    activeVaultSession?.close()
                    activeVaultSession = null
                    mutableState.value = state.value.copy(
                        screen = AuthenticationScreen.LOCKED,
                        isAuthenticating = false,
                        isErasing = true,
                        navigationSession = null,
                        openSettings = false,
                        errorMessage = null,
                    )
                    viewModelScope.launch {
                        try {
                            eraseLocalState()
                            configured = false
                            mutableState.value = state.value.copy(
                                screen = AuthenticationScreen.WELCOME,
                                selectedMethod = UnlockMethod.BIOMETRIC,
                                preferredMethod = UnlockMethod.BIOMETRIC,
                                isErasing = false,
                                errorMessage = null,
                                autoLockTimeout = AutoLockTimeout.default,
                            )
                        } catch (_: Exception) {
                            configured = true
                            mutableState.value = state.value.copy(
                                screen = AuthenticationScreen.RECOVERY_REQUIRED,
                                isErasing = false,
                                errorMessage = "Local vault erase did not complete. Your vault remains locked; verify a backup or try again after reviewing storage.",
                            )
                        }
                    }
                }
                is DeviceAuthenticator.Result.Failure -> {
                    if (result.recoveryRequired) {
                        activeVaultSession?.close()
                        activeVaultSession = null
                    }
                    mutableState.value = state.value.copy(
                        screen = if (result.recoveryRequired) AuthenticationScreen.RECOVERY_REQUIRED else state.value.screen,
                        isAuthenticating = false,
                        errorMessage = result.message,
                        navigationSession = if (result.recoveryRequired) null else state.value.navigationSession,
                    )
                }
            }
        }
        if (activeAttempt == attempt) cancellation = handle else handle.cancel()
    }

    private fun invalidateAttempt() {
        activeAttempt = null
        val old = cancellation
        cancellation = null
        old?.cancel()
    }

    internal fun checkAutoLock() {
        if (
            foreground &&
            state.value.screen in protectedScreens &&
            clock.nowMillis() - lastInteractionMillis >= state.value.autoLockTimeout.durationMillis
        ) {
            lock()
        }
    }

    private fun startAutoLockMonitor() {
        if (!autoLockMonitoringEnabled) return
        if (autoLockJob?.isActive == true) return
        autoLockJob = viewModelScope.launch {
            while (isActive) {
                delay(AUTO_LOCK_CHECK_INTERVAL_MILLIS)
                checkAutoLock()
            }
        }
    }

    override fun onCleared() {
        foreground = false
        autoLockJob?.cancel()
        autoLockJob = null
        invalidateAttempt()
        activeVaultSession?.close()
        activeVaultSession = null
    }

    private companion object {
        const val AUTO_LOCK_CHECK_INTERVAL_MILLIS = 1_000L
        val authenticationScreens = setOf(
            AuthenticationScreen.SETUP, AuthenticationScreen.LOCKED, AuthenticationScreen.CHANGE_UNLOCK,
        )
        val protectedScreens = setOf(AuthenticationScreen.UNLOCKED, AuthenticationScreen.CHANGE_UNLOCK)
    }
}
