package com.passkeycompass.security.authentication

import androidx.annotation.MainThread
import com.passkeycompass.data.vault.RestoreStorageTarget
import com.passkeycompass.domain.UnlockMethod

data class RestoreTarget(val storage: RestoreStorageTarget, val requiresReplacement: Boolean)

@MainThread
interface DeviceVaultRestorer {
    enum class Problem { AUTHENTICATION, TARGET_CHANGED, STORAGE, ACTIVATION_UNCERTAIN }
    sealed interface Result {
        data object Activated : Result
        data class Failure(val problem: Problem) : Result
    }

    fun captureRestoreTarget(): RestoreTarget

    /** Takes ownership of snapshot even on failure; clears it after the worker finishes. */
    fun restore(
        snapshot: ByteArray,
        target: RestoreTarget,
        method: UnlockMethod,
        replacementConfirmed: Boolean,
        onResult: (Result) -> Unit,
    ): DeviceAuthenticator.Cancellation
}
