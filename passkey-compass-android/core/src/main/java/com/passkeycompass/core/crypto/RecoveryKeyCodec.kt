package com.passkeycompass.core.crypto

import java.security.MessageDigest
import java.security.SecureRandom

/**
 * RFC 4648 base32 recovery material with a two-byte SHA-256 checksum.
 *
 * The key has 256 bits of CSPRNG entropy. The checksum catches common typing
 * errors; it is not an authentication mechanism and is never trusted as proof
 * that a key belongs to a backup.
 */
object RecoveryKeyCodec {
    const val KEY_BYTES = 32
    const val GROUPS = 11
    const val GROUP_LENGTH = 5
    const val DISPLAY_LENGTH = GROUPS * GROUP_LENGTH + (GROUPS - 1)
    const val MAX_INPUT_LENGTH = 128

    private const val CHECKSUM_BYTES = 2
    private const val ENCODED_CHARS = GROUPS * GROUP_LENGTH
    private const val PAYLOAD_BYTES = KEY_BYTES + CHECKSUM_BYTES
    private val random = SecureRandom()
    private const val ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567"

    fun generate(): RecoveryKeyMaterial {
        val secret = ByteArray(KEY_BYTES).also(random::nextBytes)
        return try {
            RecoveryKeyMaterial(secret, encode(secret))
        } catch (error: Exception) {
            secret.fill(0)
            throw error
        }
    }

    fun encode(secret: ByteArray): String {
        require(secret.size == KEY_BYTES) { "Recovery key must be 256 bits" }
        val checksum = MessageDigest.getInstance("SHA-256").digest(secret)
        val payload = ByteArray(PAYLOAD_BYTES)
        secret.copyInto(payload)
        checksum.copyInto(payload, KEY_BYTES, 0, CHECKSUM_BYTES)
        return try {
            format(base32Encode(payload))
        } finally {
            checksum.fill(0)
            payload.fill(0)
        }
    }

    /** Returns fresh mutable key material; the caller must clear it. */
    fun decode(display: String): ByteArray {
        require(display.length <= MAX_INPUT_LENGTH) { "Recovery key input is too long" }
        require(display.all { it.isWhitespace() || it == '-' || it in 'A'..'Z' || it in 'a'..'z' || it in '2'..'7' }) {
            "Recovery key contains an invalid character"
        }
        val normalized = display.filterNot(Char::isWhitespace).replace("-", "").uppercase(java.util.Locale.ROOT)
        require(normalized.length == ENCODED_CHARS) { "Recovery key has an invalid length" }
        val payload = base32Decode(normalized)
        require(payload.size == PAYLOAD_BYTES) { "Recovery key has an invalid payload" }
        val secret = payload.copyOfRange(0, KEY_BYTES)
        val expected = MessageDigest.getInstance("SHA-256").digest(secret)
        val actual = payload.copyOfRange(KEY_BYTES, PAYLOAD_BYTES)
        try {
            require(MessageDigest.isEqual(expected.copyOf(CHECKSUM_BYTES), actual)) {
                "Recovery key checksum is invalid"
            }
            return secret
        } catch (error: Exception) {
            secret.fill(0)
            throw error
        } finally {
            payload.fill(0)
            expected.fill(0)
            actual.fill(0)
        }
    }

    class RecoveryKeyMaterial internal constructor(
        private val secret: ByteArray,
        display: String,
    ) : AutoCloseable {
        private var displayValue: String? = display
        val display: String get() = checkNotNull(displayValue) { "Recovery key material is closed" }
        fun copySecret(): ByteArray {
            check(!closed) { "Recovery key material is closed" }
            return secret.copyOf()
        }

        private var closed = false

        override fun close() {
            if (!closed) {
                closed = true
                secret.fill(0)
                displayValue = null
            }
        }

        override fun toString(): String = "RecoveryKeyMaterial(<redacted>)"
    }

    private fun format(encoded: String): String =
        encoded.chunked(GROUP_LENGTH).joinToString("-")

    private fun base32Encode(bytes: ByteArray): String {
        val output = StringBuilder((bytes.size * 8 + 4) / 5)
        var buffer = 0
        var bits = 0
        bytes.forEach { byte ->
            buffer = (buffer shl 8) or (byte.toInt() and 0xff)
            bits += 8
            while (bits >= 5) {
                bits -= 5
                output.append(ALPHABET[(buffer ushr bits) and 31])
                buffer = if (bits == 0) 0 else buffer and ((1 shl bits) - 1)
            }
        }
        if (bits > 0) output.append(ALPHABET[(buffer shl (5 - bits)) and 31])
        require(output.length == ENCODED_CHARS) { "Recovery key encoding length is invalid" }
        return output.toString()
    }

    private fun base32Decode(value: String): ByteArray {
        val output = ByteArray(PAYLOAD_BYTES)
        var buffer = 0
        var bits = 0
        var written = 0
        try {
            value.forEach { character ->
                val digit = ALPHABET.indexOf(character)
                require(digit >= 0) { "Recovery key contains an invalid character" }
                buffer = (buffer shl 5) or digit
                bits += 5
                if (bits >= 8) {
                    bits -= 8
                    require(written < output.size) { "Recovery key payload is too large" }
                    output[written++] = (buffer ushr bits).toByte()
                    buffer = if (bits == 0) 0 else buffer and ((1 shl bits) - 1)
                }
            }
            val unusedBitsAreZero = bits == 0 || (buffer and ((1 shl bits) - 1)) == 0
            require(written == output.size && unusedBitsAreZero) { "Recovery key payload is incomplete" }
            return output
        } catch (error: Exception) {
            output.fill(0)
            throw error
        }
    }
}
