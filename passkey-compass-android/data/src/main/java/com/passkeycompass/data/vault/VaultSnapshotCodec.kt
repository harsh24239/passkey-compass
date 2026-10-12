package com.passkeycompass.data.vault

import com.passkeycompass.domain.vault.VaultEntry
import com.passkeycompass.domain.vault.VaultEntryDraft
import com.passkeycompass.domain.vault.VaultEntryId
import com.passkeycompass.domain.vault.VaultEntryValidationResult
import com.passkeycompass.domain.vault.VaultEntryValidator
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.EOFException
import java.nio.ByteBuffer
import java.nio.CharBuffer
import java.nio.charset.CharacterCodingException
import java.nio.charset.CodingErrorAction
import java.nio.charset.StandardCharsets

/**
 * Strict, bounded binary encoding for the local vault snapshot.
 *
 * This is not the portable .pcbak format. It is only the plaintext-in-memory
 * representation immediately before/after local AES-GCM encryption.
 */
internal object VaultSnapshotCodec {
    const val MAX_ENTRIES = 10_000
    const val MAX_SNAPSHOT_BYTES = 8 * 1024 * 1024
    const val MAX_ENCRYPTED_FILE_BYTES = MAX_SNAPSHOT_BYTES + 128

    private val magic = byteArrayOf(0x50, 0x43, 0x56, 0x53) // "PCVS"
    private const val FORMAT_VERSION = 1
    private const val MAX_ID_BYTES = 512
    private const val MAX_TITLE_BYTES = VaultEntryValidator.MAX_TITLE_LENGTH * 4
    private const val MAX_USERNAME_BYTES = VaultEntryValidator.MAX_USERNAME_LENGTH * 4
    private const val MAX_PASSWORD_BYTES = VaultEntryValidator.MAX_PASSWORD_LENGTH * 4
    private const val MAX_NOTES_BYTES = VaultEntryValidator.MAX_NOTES_LENGTH * 4
    private const val HEADER_BYTES = 4 + 1 + 4
    private const val LONG_BYTES = 8

    fun encode(entries: List<VaultEntry>): ByteArray {
        require(entries.size <= MAX_ENTRIES) { "Vault contains too many entries" }
        val ids = HashSet<String>(entries.size)
        val output = BoundedSnapshotOutput()
        try {
            DataOutputStream(output).use { data ->
                data.write(magic)
                data.writeByte(FORMAT_VERSION)
                data.writeInt(entries.size)
                entries.forEach { entry ->
                    require(ids.add(entry.id.value)) { "Vault contains duplicate entry ids" }
                    validateEntry(entry)
                    writeString(data, entry.id.value, MAX_ID_BYTES)
                    writeString(data, entry.title, MAX_TITLE_BYTES)
                    writeString(data, entry.username, MAX_USERNAME_BYTES)
                    writeString(data, entry.password, MAX_PASSWORD_BYTES)
                    writeString(data, entry.notes, MAX_NOTES_BYTES)
                    require(entry.createdAtEpochMillis >= 0) { "Entry creation time is invalid" }
                    require(entry.updatedAtEpochMillis >= entry.createdAtEpochMillis) { "Entry update time is invalid" }
                    data.writeLong(entry.createdAtEpochMillis)
                    data.writeLong(entry.updatedAtEpochMillis)
                }
            }
            return output.toByteArray()
        } finally {
            output.clear()
        }
    }

    fun decode(encoded: ByteArray): List<VaultEntry> {
        val input = DataInputStream(ByteArrayInputStream(encoded))
        try {
            require(encoded.size in HEADER_BYTES..MAX_SNAPSHOT_BYTES) { "Vault snapshot has an invalid size" }
            val actualMagic = ByteArray(magic.size)
            input.readFully(actualMagic)
            require(actualMagic.contentEquals(magic)) { "Vault snapshot magic is invalid" }
            require(input.readUnsignedByte() == FORMAT_VERSION) { "Vault snapshot version is unsupported" }
            val count = input.readInt()
            require(count in 0..MAX_ENTRIES) { "Vault entry count is invalid" }

            val ids = HashSet<String>(count)
            val entries = ArrayList<VaultEntry>(count)
            repeat(count) {
                val id = readString(input, MAX_ID_BYTES)
                require(ids.add(id)) { "Vault contains duplicate entry ids" }
                val title = readString(input, MAX_TITLE_BYTES)
                val username = readString(input, MAX_USERNAME_BYTES)
                val password = readString(input, MAX_PASSWORD_BYTES)
                val notes = readString(input, MAX_NOTES_BYTES)
                val createdAt = input.readLong()
                val updatedAt = input.readLong()
                require(createdAt >= 0) { "Entry creation time is invalid" }
                require(updatedAt >= createdAt) { "Entry update time is invalid" }
                val entry = VaultEntry(
                    id = VaultEntryId(id),
                    title = title,
                    username = username,
                    password = password,
                    notes = notes,
                    createdAtEpochMillis = createdAt,
                    updatedAtEpochMillis = updatedAt,
                )
                validateEntry(entry)
                entries += entry
            }
            require(input.available() == 0) { "Vault snapshot contains trailing data" }
            return entries
        } catch (error: EOFException) {
            throw IllegalArgumentException("Vault snapshot is truncated")
        } finally {
            encoded.fill(0)
        }
    }

    private fun validateEntry(entry: VaultEntry) {
        when (val validation = VaultEntryValidator.validate(
            VaultEntryDraft(
                title = entry.title,
                username = entry.username,
                password = entry.password,
                notes = entry.notes,
            ),
        )) {
            is VaultEntryValidationResult.Valid -> Unit
            is VaultEntryValidationResult.Invalid -> throw IllegalArgumentException("Vault entry failed validation")
        }
    }

    private fun writeString(output: DataOutputStream, value: String, maximumBytes: Int) {
        val encoded = try {
            StandardCharsets.UTF_8.newEncoder().onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT).encode(CharBuffer.wrap(value))
        } catch (_: CharacterCodingException) {
            throw IllegalArgumentException("Vault field contains invalid Unicode")
        }
        try {
            require(encoded.remaining() <= maximumBytes) { "Vault field is too large" }
            output.writeInt(encoded.remaining())
            if (encoded.hasArray()) {
                output.write(encoded.array(), encoded.arrayOffset() + encoded.position(), encoded.remaining())
            } else {
                while (encoded.hasRemaining()) output.writeByte(encoded.get().toInt())
            }
        } finally {
            if (encoded.hasArray()) encoded.array().fill(0)
        }
    }

    private fun readString(input: DataInputStream, maximumBytes: Int): String {
        val length = input.readInt()
        require(length in 0..maximumBytes) { "Vault field length is invalid" }
        require(length <= input.available()) { "Vault field is truncated" }
        val bytes = ByteArray(length)
        try {
            input.readFully(bytes)
            return StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT)
                .decode(ByteBuffer.wrap(bytes)).toString()
        } catch (_: CharacterCodingException) {
            throw IllegalArgumentException("Vault field is not valid UTF-8")
        } finally {
            bytes.fill(0)
        }
    }

    private class BoundedSnapshotOutput : ByteArrayOutputStream() {
        override fun write(value: Int) {
            require(count < MAX_SNAPSHOT_BYTES) { "Vault snapshot is too large" }
            super.write(value)
        }

        override fun write(bytes: ByteArray, offset: Int, length: Int) {
            require(length <= MAX_SNAPSHOT_BYTES - count) { "Vault snapshot is too large" }
            super.write(bytes, offset, length)
        }

        fun clear() { buf.fill(0); reset() }
    }
}
