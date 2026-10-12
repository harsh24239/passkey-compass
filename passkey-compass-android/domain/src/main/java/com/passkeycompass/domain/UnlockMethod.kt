package com.passkeycompass.domain

/**
 * A user-facing choice for the local device unlock prompt.
 *
 * This is not a recovery credential and is never serialized into a backup.
 */
enum class UnlockMethod {
    BIOMETRIC,
    DEVICE_CREDENTIAL,
}
