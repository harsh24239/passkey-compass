package com.passkeycompass.core.crypto

import java.security.GeneralSecurityException
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class AuthenticatedPayloadTest {
    private val key = ByteArray(AuthenticatedPayload.KEY_BYTES) { (it + 1).toByte() }
    private val nonce = ByteArray(AuthenticatedPayload.NONCE_BYTES) { (it + 11).toByte() }
    private val associatedData = "PasskeyCompass.local-vault-record.v1".encodeToByteArray()
    private val plaintext = "synthetic test payload".encodeToByteArray()

    @Test
    fun `round trip preserves plaintext when context matches`() {
        val encoded = AuthenticatedPayload.encrypt(
            key = key,
            plaintext = plaintext,
            associatedData = associatedData,
            nonceSource = AuthenticatedPayload.NonceSource { nonce.copyOf() },
        )

        assertContentEquals(
            plaintext,
            AuthenticatedPayload.decrypt(key, encoded, associatedData),
        )
        assertTrue(encoded.copyOfRange(0, 4).contentEquals(byteArrayOf(0x50, 0x43, 0x41, 0x47)))
    }

    @Test
    fun `tampered ciphertext is rejected`() {
        val encoded = encryptedPayload().also { it[it.lastIndex] = (it.last().toInt() xor 1).toByte() }

        assertFailsWith<AuthenticatedPayload.AuthenticatedPayloadException> {
            AuthenticatedPayload.decrypt(key, encoded, associatedData)
        }
    }

    @Test
    fun `wrong key and associated data are rejected`() {
        val encoded = encryptedPayload()
        val wrongKey = key.copyOf().also { it[0] = (it[0].toInt() xor 1).toByte() }
        val wrongContext = "PasskeyCompass.other-purpose.v1".encodeToByteArray()

        assertFailsWith<AuthenticatedPayload.AuthenticatedPayloadException> {
            AuthenticatedPayload.decrypt(wrongKey, encoded, associatedData)
        }
        assertFailsWith<AuthenticatedPayload.AuthenticatedPayloadException> {
            AuthenticatedPayload.decrypt(key, encoded, wrongContext)
        }
    }

    @Test
    fun `malformed and unsupported payloads are rejected before decryption`() {
        val encoded = encryptedPayload()
        val unsupportedVersion = encoded.copyOf().also { it[4] = 2 }
        val invalidMagic = encoded.copyOf().also { it[0] = 0 }
        val truncated = encoded.copyOf(encoded.size - 1)

        assertFailsWith<IllegalArgumentException> {
            AuthenticatedPayload.decrypt(key, unsupportedVersion, associatedData)
        }
        assertFailsWith<IllegalArgumentException> {
            AuthenticatedPayload.decrypt(key, invalidMagic, associatedData)
        }
        assertFailsWith<GeneralSecurityException> {
            AuthenticatedPayload.decrypt(key, truncated, associatedData)
        }
    }

    @Test
    fun `key and plaintext bounds are enforced`() {
        assertFailsWith<IllegalArgumentException> {
            AuthenticatedPayload.encrypt(ByteArray(AuthenticatedPayload.KEY_BYTES - 1), plaintext)
        }
        assertFailsWith<IllegalArgumentException> {
            AuthenticatedPayload.encrypt(key, ByteArray(AuthenticatedPayload.MAX_PLAINTEXT_BYTES + 1))
        }
        assertFailsWith<IllegalArgumentException> {
            AuthenticatedPayload.decrypt(ByteArray(AuthenticatedPayload.KEY_BYTES - 1), encryptedPayload())
        }
    }

    private fun encryptedPayload(): ByteArray = AuthenticatedPayload.encrypt(
        key = key,
        plaintext = plaintext,
        associatedData = associatedData,
        nonceSource = AuthenticatedPayload.NonceSource { nonce.copyOf() },
    )
}
