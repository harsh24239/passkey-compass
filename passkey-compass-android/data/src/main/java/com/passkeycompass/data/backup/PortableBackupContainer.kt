package com.passkeycompass.data.backup

import com.passkeycompass.core.crypto.HkdfSha256
import com.passkeycompass.core.crypto.RecoveryKeyCodec
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.security.GeneralSecurityException
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Version 1 portable backup container.
 *
 * The container carries only public context, an encrypted backup-key capsule,
 * and an independently authenticated encrypted snapshot. It never contains the
 * human-readable recovery key or its raw bytes.
 *
 * This is separate from the local-vault file format and from
 * [com.passkeycompass.core.crypto.AuthenticatedPayload]. It is a format
 * boundary, not a claim that SAF export/restore activation is complete.
 */
object PortableBackupContainer {
    const val MAX_SNAPSHOT_BYTES = 8 * 1024 * 1024

    private const val VERSION = 1
    private const val SUITE_AES_256_GCM_HKDF_SHA256 = 1
    private const val KEY_BYTES = 32
    private const val NONCE_BYTES = 12
    private const val TAG_BITS = 128
    private const val TAG_BYTES = TAG_BITS / 8
    private const val SALT_BYTES = 16
    private const val EPOCH_BYTES = 16
    private const val CAPSULE_BYTES = KEY_BYTES + TAG_BYTES
    private const val HEADER_BYTES = 4 + 1 + 1 + SALT_BYTES + EPOCH_BYTES + NONCE_BYTES + NONCE_BYTES + 4
    const val MAX_FILE_BYTES = HEADER_BYTES + CAPSULE_BYTES + MAX_SNAPSHOT_BYTES + TAG_BYTES
    private val MAGIC = byteArrayOf(0x50, 0x43, 0x42, 0x4b) // "PCBK"
    private val random = SecureRandom()
    private val recoveryInfoPrefix = "PasskeyCompass.recovery-wrap.v1".encodeToByteArray()
    private val capsuleLabel = "capsule".encodeToByteArray()
    private val snapshotLabel = "snapshot".encodeToByteArray()

    class UnsupportedVersionException : IllegalArgumentException("Backup version is unsupported")
    class UnsupportedSuiteException : IllegalArgumentException("Backup cryptographic suite is unsupported")

    data class BackupMetadata(val snapshotBytes: Int, val fileBytes: Int, val recoveryEpoch: String)

    /** Validates public framing without attempting decryption or exposing records. */
    fun inspect(encoded: ByteArray): BackupMetadata {
        require(encoded.size in HEADER_BYTES + CAPSULE_BYTES + TAG_BYTES + 1..MAX_FILE_BYTES) {
            "Backup file size is invalid"
        }
        val header = encoded.copyOfRange(0, HEADER_BYTES)
        val parsed = parseHeader(header)
        return try {
            val expectedSize = HEADER_BYTES + CAPSULE_BYTES + parsed.snapshotLength + TAG_BYTES
            require(encoded.size == expectedSize) { "Backup file has trailing or missing data" }
            BackupMetadata(snapshotBytes = parsed.snapshotLength, fileBytes = encoded.size, recoveryEpoch = parsed.epoch.joinToString("") { (it.toInt() and 0xff).toString(16).padStart(2, '0') })
        } finally {
            // parseHeader's fields are public context, not secret, but clear
            // them to keep parser lifetime bounded and consistent.
            parsed.clear()
            header.fill(0)
        }
    }

    fun create(snapshot: ByteArray, recoverySecret: ByteArray): ByteArray {
        require(snapshot.isNotEmpty() && snapshot.size <= MAX_SNAPSHOT_BYTES) {
            "Backup snapshot size is invalid"
        }
        require(recoverySecret.size == RecoveryKeyCodec.KEY_BYTES) {
            "Recovery secret must be 256 bits"
        }

        val salt = ByteArray(SALT_BYTES).also(random::nextBytes)
        val epoch = ByteArray(EPOCH_BYTES).also(random::nextBytes)
        val capsuleNonce = ByteArray(NONCE_BYTES).also(random::nextBytes)
        val snapshotNonce = ByteArray(NONCE_BYTES).also(random::nextBytes)
        val backupKey = ByteArray(KEY_BYTES).also(random::nextBytes)
        var recoveryWrappingKey: ByteArray? = null
        var capsuleAad: ByteArray? = null
        var snapshotAad: ByteArray? = null
        try {
            val header = header(salt, epoch, capsuleNonce, snapshotNonce, snapshot.size)
            val wrappingKey = HkdfSha256.deriveKey(
                inputKeyMaterial = recoverySecret,
                salt = salt,
                info = recoveryInfoPrefix + epoch,
                outputBytes = KEY_BYTES,
            )
            recoveryWrappingKey = wrappingKey
            capsuleAad = header + capsuleLabel
            val capsule = encrypt(wrappingKey, capsuleNonce, backupKey, capsuleAad)
            require(capsule.size == CAPSULE_BYTES) { "Backup key capsule has an invalid size" }
            snapshotAad = header + capsule + snapshotLabel
            val encryptedSnapshot = encrypt(backupKey, snapshotNonce, snapshot, snapshotAad)
            return header + capsule + encryptedSnapshot
        } finally {
            salt.fill(0)
            epoch.fill(0)
            capsuleNonce.fill(0)
            snapshotNonce.fill(0)
            backupKey.fill(0)
            recoveryWrappingKey?.fill(0)
            capsuleAad?.fill(0)
            snapshotAad?.fill(0)
        }
    }

    /** Returns the fully authenticated plaintext snapshot; the caller must clear it. */
    fun restore(encoded: ByteArray, recoverySecret: ByteArray): ByteArray {
        require(recoverySecret.size == RecoveryKeyCodec.KEY_BYTES) {
            "Recovery secret must be 256 bits"
        }
        inspect(encoded)
        val header = encoded.copyOfRange(0, HEADER_BYTES)
        val parsed = parseHeader(header)
        val expectedSize = HEADER_BYTES + CAPSULE_BYTES + parsed.snapshotLength + TAG_BYTES
        require(encoded.size == expectedSize) { "Backup file has trailing or missing data" }
        val capsule = encoded.copyOfRange(HEADER_BYTES, HEADER_BYTES + CAPSULE_BYTES)
        val encryptedSnapshot = encoded.copyOfRange(HEADER_BYTES + CAPSULE_BYTES, encoded.size)
        var recoveryWrappingKey: ByteArray? = null
        var backupKey: ByteArray? = null
        var capsuleAad: ByteArray? = null
        var snapshotAad: ByteArray? = null
        try {
            val wrappingKey = HkdfSha256.deriveKey(
                inputKeyMaterial = recoverySecret,
                salt = parsed.salt,
                info = recoveryInfoPrefix + parsed.epoch,
                outputBytes = KEY_BYTES,
            )
            recoveryWrappingKey = wrappingKey
            capsuleAad = header + capsuleLabel
            val unwrappedBackupKey = decrypt(wrappingKey, parsed.capsuleNonce, capsule, capsuleAad)
            backupKey = unwrappedBackupKey
            require(unwrappedBackupKey.size == KEY_BYTES) { "Backup key capsule is invalid" }
            snapshotAad = header + capsule + snapshotLabel
            return decrypt(unwrappedBackupKey, parsed.snapshotNonce, encryptedSnapshot, snapshotAad)
        } finally {
            header.fill(0)
            parsed.clear()
            capsule.fill(0)
            encryptedSnapshot.fill(0)
            recoveryWrappingKey?.fill(0)
            backupKey?.fill(0)
            capsuleAad?.fill(0)
            snapshotAad?.fill(0)
        }
    }

    class PortableBackupAuthenticationException(message: String, cause: Throwable? = null) : GeneralSecurityException(message, cause)

    private data class ParsedHeader(
        val salt: ByteArray,
        val epoch: ByteArray,
        val capsuleNonce: ByteArray,
        val snapshotNonce: ByteArray,
        val snapshotLength: Int,
    ) {
        fun clear() {
            salt.fill(0)
            epoch.fill(0)
            capsuleNonce.fill(0)
            snapshotNonce.fill(0)
        }
    }

    private fun header(
        salt: ByteArray,
        epoch: ByteArray,
        capsuleNonce: ByteArray,
        snapshotNonce: ByteArray,
        snapshotLength: Int,
    ): ByteArray = ByteArrayOutputStream(HEADER_BYTES).also { output ->
        DataOutputStream(output).use { data ->
            data.write(MAGIC)
            data.writeByte(VERSION)
            data.writeByte(SUITE_AES_256_GCM_HKDF_SHA256)
            data.write(salt)
            data.write(epoch)
            data.write(capsuleNonce)
            data.write(snapshotNonce)
            data.writeInt(snapshotLength)
        }
    }.toByteArray()

    private fun parseHeader(header: ByteArray): ParsedHeader {
        require(header.size == HEADER_BYTES) { "Backup header is invalid" }
        require(header.copyOfRange(0, MAGIC.size).contentEquals(MAGIC)) { "Backup magic is invalid" }
        if (header[MAGIC.size].toInt() != VERSION) throw UnsupportedVersionException()
        if (header[MAGIC.size + 1].toInt() != SUITE_AES_256_GCM_HKDF_SHA256) throw UnsupportedSuiteException()
        val saltStart = MAGIC.size + 2
        val epochStart = saltStart + SALT_BYTES
        val capsuleNonceStart = epochStart + EPOCH_BYTES
        val snapshotNonceStart = capsuleNonceStart + NONCE_BYTES
        val lengthStart = snapshotNonceStart + NONCE_BYTES
        val snapshotLength = readInt(header, lengthStart)
        require(snapshotLength in 1..MAX_SNAPSHOT_BYTES) { "Backup snapshot length is invalid" }
        return ParsedHeader(
            salt = header.copyOfRange(saltStart, epochStart),
            epoch = header.copyOfRange(epochStart, capsuleNonceStart),
            capsuleNonce = header.copyOfRange(capsuleNonceStart, snapshotNonceStart),
            snapshotNonce = header.copyOfRange(snapshotNonceStart, lengthStart),
            snapshotLength = snapshotLength,
        )
    }

    private fun readInt(bytes: ByteArray, offset: Int): Int =
        ((bytes[offset].toInt() and 0xff) shl 24) or
            ((bytes[offset + 1].toInt() and 0xff) shl 16) or
            ((bytes[offset + 2].toInt() and 0xff) shl 8) or
            (bytes[offset + 3].toInt() and 0xff)

    private fun encrypt(key: ByteArray, nonce: ByteArray, plaintext: ByteArray, aad: ByteArray): ByteArray = try {
        Cipher.getInstance(TRANSFORMATION).run {
            init(Cipher.ENCRYPT_MODE, SecretKeySpec(key, KEY_ALGORITHM), GCMParameterSpec(TAG_BITS, nonce))
            updateAAD(aad)
            doFinal(plaintext)
        }
    } catch (error: GeneralSecurityException) {
        throw IllegalStateException("Portable backup encryption is unavailable", error)
    }

    private fun decrypt(key: ByteArray, nonce: ByteArray, ciphertext: ByteArray, aad: ByteArray): ByteArray = try {
        Cipher.getInstance(TRANSFORMATION).run {
            init(Cipher.DECRYPT_MODE, SecretKeySpec(key, KEY_ALGORITHM), GCMParameterSpec(TAG_BITS, nonce))
            updateAAD(aad)
            doFinal(ciphertext)
        }
    } catch (error: GeneralSecurityException) {
        throw PortableBackupAuthenticationException("Backup key or file could not be authenticated", error)
    }

    private const val KEY_ALGORITHM = "AES"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
}
