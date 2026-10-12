package com.passkeycompass.core.crypto

import java.security.GeneralSecurityException
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Versioned authenticated encryption for bounded local payloads.
 *
 * This is a primitive wrapper for the local-vault work. It is not the
 * portable .pcbak format and must not be used to imply that backup/recovery is
 * implemented. Callers must bind the payload to its purpose with associated
 * data and must keep the key outside this value object.
 */
object AuthenticatedPayload {
    const val KEY_BYTES = 32
    const val NONCE_BYTES = 12
    const val TAG_BITS = 128
    const val MAX_PLAINTEXT_BYTES = 8 * 1024 * 1024
    const val MAX_ASSOCIATED_DATA_BYTES = 64 * 1024

    private val magic = byteArrayOf(0x50, 0x43, 0x41, 0x47) // "PCAG"
    private const val FORMAT_VERSION = 1
    private const val HEADER_BYTES = 4 + 1 + NONCE_BYTES
    private const val TAG_BYTES = TAG_BITS / 8

    /** Encrypts [plaintext] with AES-GCM and authenticates [associatedData]. */
    fun encrypt(
        key: ByteArray,
        plaintext: ByteArray,
        associatedData: ByteArray = ByteArray(0),
    ): ByteArray = encrypt(key, plaintext, associatedData, SecureRandomNonceSource())

    /**
     * Decrypts and authenticates a payload. No plaintext is returned unless
     * the complete payload, version, key, and associated data are valid.
     */
    fun decrypt(
        key: ByteArray,
        encoded: ByteArray,
        associatedData: ByteArray = ByteArray(0),
    ): ByteArray {
        validateKey(key)
        validateAssociatedData(associatedData)
        require(encoded.size in MIN_ENCODED_BYTES..MAX_ENCODED_BYTES) { "Encrypted payload has an invalid size" }
        require(encoded.copyOfRange(0, magic.size).contentEquals(magic)) { "Encrypted payload magic is invalid" }
        require(encoded[magic.size].toInt() == FORMAT_VERSION) { "Encrypted payload version is unsupported" }

        val nonceStart = magic.size + 1
        val nonce = encoded.copyOfRange(nonceStart, nonceStart + NONCE_BYTES)
        val ciphertext = encoded.copyOfRange(HEADER_BYTES, encoded.size)
        val plaintext = try {
            Cipher.getInstance(TRANSFORMATION).run {
                init(
                    Cipher.DECRYPT_MODE,
                    SecretKeySpec(key, KEY_ALGORITHM),
                    GCMParameterSpec(TAG_BITS, nonce),
                )
                updateAAD(associatedData)
                doFinal(ciphertext)
            }
        } catch (error: GeneralSecurityException) {
            throw AuthenticatedPayloadException("Encrypted payload could not be authenticated")
        }
        require(plaintext.size <= MAX_PLAINTEXT_BYTES) { "Encrypted payload is too large" }
        return plaintext
    }

    /** Testable constructor path; production callers should use [encrypt]. */
    internal fun encrypt(
        key: ByteArray,
        plaintext: ByteArray,
        associatedData: ByteArray,
        nonceSource: NonceSource,
    ): ByteArray {
        validateKey(key)
        require(plaintext.size <= MAX_PLAINTEXT_BYTES) { "Plaintext is too large" }
        validateAssociatedData(associatedData)
        val nonce = nonceSource.nextNonce()
        require(nonce.size == NONCE_BYTES) { "Nonce source returned an invalid size" }

        val ciphertext = try {
            Cipher.getInstance(TRANSFORMATION).run {
                init(
                    Cipher.ENCRYPT_MODE,
                    SecretKeySpec(key, KEY_ALGORITHM),
                    GCMParameterSpec(TAG_BITS, nonce),
                )
                updateAAD(associatedData)
                doFinal(plaintext)
            }
        } catch (error: GeneralSecurityException) {
            throw AuthenticatedPayloadException("Encrypted payload could not be created")
        }
        return magic + byteArrayOf(FORMAT_VERSION.toByte()) + nonce + ciphertext
    }

    private fun validateKey(key: ByteArray) {
        require(key.size == KEY_BYTES) { "AES-GCM key must be 256 bits" }
    }

    private fun validateAssociatedData(associatedData: ByteArray) {
        require(associatedData.size <= MAX_ASSOCIATED_DATA_BYTES) { "Associated data is too large" }
    }

    private class SecureRandomNonceSource : NonceSource {
        private val random = SecureRandom()

        override fun nextNonce(): ByteArray = ByteArray(NONCE_BYTES).also(random::nextBytes)
    }

    internal fun interface NonceSource {
        fun nextNonce(): ByteArray
    }

    class AuthenticatedPayloadException(message: String) : GeneralSecurityException(message)

    private const val KEY_ALGORITHM = "AES"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val MIN_ENCODED_BYTES = HEADER_BYTES + TAG_BYTES
    private const val MAX_ENCODED_BYTES = HEADER_BYTES + MAX_PLAINTEXT_BYTES + TAG_BYTES
}
