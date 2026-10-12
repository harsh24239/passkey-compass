package com.passkeycompass.core.crypto

/**
 * Strict in-memory encoding for the local vault key envelope plaintext.
 *
 * The encoded value is intended to be encrypted by an authentication-bound
 * Android Keystore operation before it reaches disk. This class does not
 * encrypt, derive, or retain keys; it only gives the encrypted envelope a
 * bounded versioned payload and rejects ambiguous input.
 */
object VaultKeyEnvelope {
    const val KEY_BYTES = 32
    const val ENCODED_BYTES = 4 + 1 + KEY_BYTES

    private val magic = byteArrayOf(0x50, 0x43, 0x56, 0x4b) // "PCVK"
    private const val FORMAT_VERSION = 1

    fun encode(vaultKey: ByteArray): ByteArray {
        require(vaultKey.size == KEY_BYTES) { "Vault key must be 256 bits" }
        return magic + byteArrayOf(FORMAT_VERSION.toByte()) + vaultKey.copyOf()
    }

    fun decode(encoded: ByteArray): ByteArray {
        require(encoded.size == ENCODED_BYTES) { "Vault key envelope has an invalid size" }
        require(encoded.copyOfRange(0, magic.size).contentEquals(magic)) {
            "Vault key envelope magic is invalid"
        }
        require(encoded[magic.size].toInt() == FORMAT_VERSION) {
            "Vault key envelope version is unsupported"
        }
        return encoded.copyOfRange(magic.size + 1, encoded.size)
    }
}
