package com.passkeycompass.core.common

/**
 * Authenticated marker payload used only to prove that the device-bound key
 * can be used. It is not the vault and contains no user data.
 */
object VaultMarker {
    private val payload = "PasskeyCompass.vault-marker.v1".encodeToByteArray()

    fun payload(): ByteArray = payload.copyOf()

    fun isValid(candidate: ByteArray): Boolean = candidate.contentEquals(payload)
}
