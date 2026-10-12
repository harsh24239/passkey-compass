package com.passkeycompass.security.authentication

import androidx.annotation.MainThread
import com.passkeycompass.core.security.session.VaultSession
import com.passkeycompass.domain.UnlockMethod

/** Platform boundary. Success must mean the authenticated cryptographic operation completed. */
@MainThread
interface DeviceAuthenticator {
    enum class Operation { SETUP, UNLOCK, CHANGE_PREFERENCE, ERASE }

    sealed interface Result {
        data class Success(val session: VaultSession, val preferenceRemembered: Boolean = true) : Result
        data class Failure(val message: String, val recoveryRequired: Boolean = false) : Result
    }

    fun interface Cancellation {
        fun cancel()
    }

    /**
     * The terminal callback runs on the main thread, possibly before this method
     * returns. Success transfers session ownership to the receiver, which must
     * close it even when rejecting a stale result.
     */
    fun authenticate(
        method: UnlockMethod,
        operation: Operation,
        onResult: (Result) -> Unit,
    ): Cancellation
}
