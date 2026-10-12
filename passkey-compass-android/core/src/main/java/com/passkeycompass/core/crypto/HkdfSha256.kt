package com.passkeycompass.core.crypto

import com.google.crypto.tink.subtle.Hkdf
import java.security.GeneralSecurityException

/**
 * Bounded wrapper around Google Tink's HKDF-SHA-256 (RFC 5869).
 *
 * This is a KDF wrapper, not password hashing. RecoveryKeyCodec supplies
 * uniformly random key material, not a user-selected password.
 */
object HkdfSha256 {
    const val HASH_BYTES = 32
    private const val MAX_OUTPUT_BYTES = 255 * HASH_BYTES

    fun deriveKey(
        inputKeyMaterial: ByteArray,
        salt: ByteArray,
        info: ByteArray,
        outputBytes: Int,
    ): ByteArray {
        require(inputKeyMaterial.isNotEmpty()) { "HKDF input key material must not be empty" }
        require(salt.size <= 1024) { "HKDF salt is too large" }
        require(info.size <= 1024) { "HKDF info is too large" }
        require(outputBytes in 1..MAX_OUTPUT_BYTES) { "HKDF output size is invalid" }

        return try {
            Hkdf.computeHkdf("HMACSHA256", inputKeyMaterial, salt, info, outputBytes)
        } catch (error: GeneralSecurityException) {
            throw IllegalStateException("HKDF-SHA-256 is unavailable", error)
        }
    }
}
