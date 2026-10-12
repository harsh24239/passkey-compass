package com.passkeycompass.data.backup

import com.passkeycompass.core.crypto.AuthenticatedPayload
import com.passkeycompass.data.vault.DirectorySync
import com.passkeycompass.data.vault.EncryptedVaultRepository
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.io.FileOutputStream
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.security.MessageDigest
import java.util.UUID
import java.util.concurrent.CancellationException

enum class RecoveryCoverage { NOT_CHECKED, CURRENT, STALE, UNAVAILABLE }
data class RecoveryReadiness(
    val coverage: RecoveryCoverage = RecoveryCoverage.NOT_CHECKED,
    val checkedAtMillis: Long? = null,
    val kitNumber: Long? = null,
    val epoch: String? = null,
) {
    override fun toString() = "RecoveryReadiness(coverage=$coverage, details=<redacted>)"
}

class BackupExportReceipt internal constructor(
    internal val revision: String,
    internal val epoch: String,
    internal val backupDigest: String,
    internal val accountCount: Int,
) { override fun toString() = "BackupExportReceipt(<redacted>)" }

class PreparedBackup(val encryptedBackup: ByteArray, val receipt: BackupExportReceipt? = null) {
    override fun toString() = "PreparedBackup(<redacted>)"
}

interface RecoveryKitTracker {
    fun readiness(): RecoveryReadiness
    /** Must authenticate the complete backup before writing a successful local check. */
    fun confirmKit(receipt: BackupExportReceipt, encoded: ByteArray, recoverySecret: ByteArray, checkCancelled: () -> Unit = {}): RecoveryReadiness
}

class RecoveryMetadataException(cause: Throwable) : IllegalStateException("Recovery check record could not be saved", cause)

/** AEAD-protected per-vault metadata. Contains no recovery secret, URI, or credential hashes. */
class RecoveryMetadataStore(
    private val repository: EncryptedVaultRepository,
    private val directorySync: DirectorySync = DirectorySync.Android,
    private val nowMillis: () -> Long = System::currentTimeMillis,
    private val beforePublish: () -> Unit = {},
) {
    private val file get() = repository.storageFile.parentFile!!.resolve(FILE_NAME)

    fun readiness(): RecoveryReadiness = try {
        repository.withRevision { key, revision -> readiness(readRecord(key), revision.token) }
    } catch (_: Exception) { RecoveryReadiness(RecoveryCoverage.UNAVAILABLE) }

    internal fun requireCurrent(key: ByteArray, revision: String) {
        check(readiness(readRecord(key), revision).coverage == RecoveryCoverage.CURRENT) { "Check a kit for the current vault before cleanup" }
    }

    internal fun record(receipt: BackupExportReceipt, checkCancelled: () -> Unit = {}): RecoveryReadiness = try {
        repository.withRevision { key, revision ->
            checkCancelled()
            // A newly authenticated kit may repair a corrupt metadata record.
            // Never silently count an unreadable old record as a successful check.
            val previous = runCatching { readRecord(key) }.getOrNull()
            if (previous != null && previous.digest == receipt.backupDigest && previous.epoch == receipt.epoch && previous.revision == receipt.revision) {
                // A prior attempt may have renamed the record but failed fsync.
                // Idempotent confirmation still needs a durable directory entry.
                repository.commitWhileActive { checkCancelled(); directorySync.sync(file.parentFile!!) }
                return@withRevision readiness(previous, revision.token)
            }
            val next = Record(receipt.revision, receipt.epoch, receipt.backupDigest, nowMillis(), Math.addExact(previous?.number ?: 0, 1), receipt.accountCount)
            val plaintext = encode(next)
            val encrypted = try { AuthenticatedPayload.encrypt(key, plaintext, AAD) } finally { plaintext.fill(0) }
            val temporary = file.parentFile!!.resolve(".$FILE_NAME.${UUID.randomUUID()}.tmp")
            try {
                Files.createFile(temporary.toPath())
                FileOutputStream(temporary).use { it.write(encrypted); it.fd.sync() }
                beforePublish()
                repository.commitWhileActive {
                    // Synchronous verification/I/O may outlive coroutine cancellation.
                    // Once publication starts it may finish, as with restore activation.
                    checkCancelled()
                    Files.move(temporary.toPath(), file.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
                    directorySync.sync(file.parentFile!!)
                }
            } finally {
                encrypted.fill(0)
                runCatching { temporary.delete() }
            }
            readiness(next, revision.token)
        }
    } catch (error: CancellationException) { throw error }
      catch (error: Exception) { throw RecoveryMetadataException(error) }

    private fun readRecord(key: ByteArray): Record? {
        if (!Files.exists(file.toPath(), java.nio.file.LinkOption.NOFOLLOW_LINKS)) return null
        require(file.isFile && !Files.isSymbolicLink(file.toPath())) { "Invalid recovery metadata" }
        val encoded = file.inputStream().use { input ->
            val buffer = ByteArray(MAX_FILE_BYTES + 1)
            var total = 0
            while (total < buffer.size) {
                val read = input.read(buffer, total, buffer.size - total)
                if (read < 0) break
                check(read > 0) { "Metadata read stalled" }
                total += read
            }
            require(total <= MAX_FILE_BYTES)
            buffer.copyOf(total)
        }
        val plaintext = AuthenticatedPayload.decrypt(key, encoded, AAD)
        return try { decode(plaintext) } finally { plaintext.fill(0); encoded.fill(0) }
    }

    private fun readiness(record: Record?, revision: String): RecoveryReadiness = if (record == null) RecoveryReadiness() else RecoveryReadiness(
        if (record.revision == revision) RecoveryCoverage.CURRENT else RecoveryCoverage.STALE,
        record.checkedAt, record.number, record.epoch,
    )

    private data class Record(val revision: String, val epoch: String, val digest: String, val checkedAt: Long, val number: Long, val count: Int)
    private fun encode(record: Record): ByteArray {
        validate(record)
        val output = ByteArrayOutputStream()
        DataOutputStream(output).use { data ->
            data.write(MAGIC)
            data.write(hexBytes(record.revision)); data.write(hexBytes(record.epoch)); data.write(hexBytes(record.digest))
            data.writeLong(record.checkedAt); data.writeLong(record.number); data.writeInt(record.count)
        }
        return output.toByteArray()
    }

    private fun decode(bytes: ByteArray): Record {
        require(bytes.size == RECORD_BYTES)
        val data = DataInputStream(ByteArrayInputStream(bytes))
        val magic = ByteArray(5).also(data::readFully)
        require(magic.contentEquals(MAGIC))
        fun field(size: Int) = ByteArray(size).also(data::readFully).hex()
        return Record(field(32), field(16), field(32), data.readLong(), data.readLong(), data.readInt()).also(::validate)
    }

    private fun validate(record: Record) {
        require(HEX64.matches(record.revision) && HEX32.matches(record.epoch) && HEX64.matches(record.digest))
        require(record.checkedAt >= 0 && record.number > 0 && record.count in 0..10_000)
    }

    companion object {
        const val FILE_NAME = "recovery-check.v1"
        private const val MAX_FILE_BYTES = 512
        private const val RECORD_BYTES = 5 + 32 + 16 + 32 + 8 + 8 + 4
        private val MAGIC = byteArrayOf(0x50, 0x43, 0x52, 0x43, 1) // PCRC v1
        private val AAD = "PasskeyCompass.recovery-check.v1".encodeToByteArray()
        private val HEX64 = Regex("[0-9a-f]{64}")
        private val HEX32 = Regex("[0-9a-f]{32}")
        internal fun digest(bytes: ByteArray): String = MessageDigest.getInstance("SHA-256").digest(bytes).hex()
        private fun ByteArray.hex() = joinToString("") { (it.toInt() and 0xff).toString(16).padStart(2, '0') }
        private fun hexBytes(value: String) = value.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
    }
}
