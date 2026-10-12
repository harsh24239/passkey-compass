package com.passkeycompass.data.vault

import com.passkeycompass.core.crypto.AuthenticatedPayload
import com.passkeycompass.core.security.session.VaultSession
import com.passkeycompass.data.backup.RecoveryMetadataStore
import com.passkeycompass.domain.vault.VaultEntry
import com.passkeycompass.domain.vault.VaultEntryId
import com.passkeycompass.domain.vault.VaultEntrySummary
import com.passkeycompass.domain.vault.VaultRepository
import java.io.File
import java.io.FileOutputStream
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.Locale
import java.util.UUID
import java.lang.ref.WeakReference

enum class VaultWriteCheckpoint { TEMPORARY_SYNCED, SNAPSHOT_RENAMED, DIRECTORY_SYNCED }
class VaultWriteUncertainException(cause: Throwable) : IllegalStateException("Vault write outcome needs unlock verification", cause)

/**
 * Encrypted local vault repository.
 *
 * The repository is session-bound: every operation obtains a temporary vault
 * key copy from [session], authenticates the complete snapshot, and clears the
 * copy through VaultSession. The file is private app storage and is not the
 * portable backup format.
 */
class EncryptedVaultRepository(
    private val file: File,
    private val session: VaultSession,
    internal val authenticatedEnvelopeDigest: String? = null,
    private val directorySync: DirectorySync = DirectorySync.Android,
    private val checkpoint: (VaultWriteCheckpoint) -> Unit = {},
) : VaultRepository {
    private val monitor = monitorFor(file)
    internal val storageFile get() = file
    internal data class Revision(val token: String, val accountCount: Int)
    class ExportSnapshot internal constructor(val snapshot: ByteArray, val revision: String, val accountCount: Int)

    internal fun <T> withRevision(block: (ByteArray, Revision) -> T): T = synchronized(monitor) {
        session.withKey { key ->
            val encoded = readEncoded()
            val count = VaultSnapshotCodec.decode(AuthenticatedPayload.decrypt(key, encoded, ASSOCIATED_DATA)).size
            block(key, Revision(RecoveryMetadataStore.digest(encoded), count))
        }
    }

    internal fun <T> commitWhileActive(block: () -> T): T = session.commitWhileActive(block)

    override suspend fun listSummaries(query: String): List<VaultEntrySummary> = synchronized(monitor) {
        session.withKey { key ->
            val normalizedQuery = query.trim().lowercase(Locale.ROOT)
            readEntries(key)
                .asSequence()
                .filter { normalizedQuery.isEmpty() || it.title.lowercase(Locale.ROOT).contains(normalizedQuery) || it.username.lowercase(Locale.ROOT).contains(normalizedQuery) }
                .map { entry ->
                    VaultEntrySummary(
                        id = entry.id,
                        title = entry.title,
                        username = entry.username,
                        updatedAtEpochMillis = entry.updatedAtEpochMillis,
                    )
                }
                .toList()
        }
    }

    override suspend fun get(id: VaultEntryId): VaultEntry? = synchronized(monitor) {
        session.withKey { key -> readEntries(key).firstOrNull { it.id == id } }
    }

    override suspend fun save(entry: VaultEntry) = synchronized(monitor) {
        session.withKey { key ->
            val entries = readEntries(key)
            val index = entries.indexOfFirst { it.id == entry.id }
            if (index >= 0) entries[index] = entry else entries += entry
            writeEntries(key, entries)
        }
    }

    override suspend fun delete(id: VaultEntryId) = synchronized(monitor) {
        session.withKey { key ->
            val entries = readEntries(key)
            val removed = entries.removeIf { it.id == id }
            if (removed) writeEntries(key, entries)
        }
    }

    /** Authenticates and fully parses the local snapshot without exposing records to UI. */
    fun validate() = synchronized(monitor) {
        session.withKey { key -> readEntries(key).size }
        Unit
    }

    /**
     * Returns a fresh logical snapshot for portable backup encryption. The
     * caller owns the returned plaintext bytes and must clear them after use.
     */
    fun exportSnapshotForBackup(): ByteArray = synchronized(monitor) {
        exportWithRevision().snapshot
    }

    fun exportWithRevision(): ExportSnapshot = synchronized(monitor) {
        var snapshot: ByteArray? = null
        try {
            session.withKey { key ->
                val encoded = readEncoded()
                val entries = VaultSnapshotCodec.decode(AuthenticatedPayload.decrypt(key, encoded, ASSOCIATED_DATA))
                val bytes = VaultSnapshotCodec.encode(entries).also { snapshot = it }
                ExportSnapshot(bytes, RecoveryMetadataStore.digest(encoded), entries.size)
            }
        } catch (error: Exception) {
            snapshot?.fill(0)
            throw error
        }
    }

    private fun readEntries(key: ByteArray): MutableList<VaultEntry> {
        return VaultSnapshotCodec.decode(AuthenticatedPayload.decrypt(key, readEncoded(), ASSOCIATED_DATA)).toMutableList()
    }

    private fun readEncoded(): ByteArray {
        check(file.isFile) { "The configured encrypted vault is unavailable" }
        val encoded = file.inputStream().use { input ->
            // Read at most one byte beyond the bound, including if a file grows
            // after stat. A length check followed by readBytes is not bounded.
            val output = java.io.ByteArrayOutputStream()
            val buffer = ByteArray(8192)
            var total = 0
            while (true) {
                val remaining = VaultSnapshotCodec.MAX_ENCRYPTED_FILE_BYTES - total
                val read = input.read(buffer, 0, minOf(buffer.size, remaining + 1))
                if (read < 0) break
                total += read
                require(total <= VaultSnapshotCodec.MAX_ENCRYPTED_FILE_BYTES) { "Encrypted vault file is too large" }
                output.write(buffer, 0, read)
            }
            output.toByteArray()
        }
        return encoded
    }

    private fun writeEntries(key: ByteArray, entries: List<VaultEntry>) {
        val snapshot = VaultSnapshotCodec.encode(entries)
        val encrypted = try {
            AuthenticatedPayload.encrypt(key, snapshot, ASSOCIATED_DATA)
        } finally {
            snapshot.fill(0)
        }
        atomicWrite(encrypted)
    }

    private fun atomicWrite(encoded: ByteArray) {
        val parent = file.parentFile ?: error("Vault file must have a parent directory")
        require(parent.exists() || parent.mkdirs()) { "Vault directory could not be created" }
        val temporary = File(parent, ".${file.name}.${UUID.randomUUID()}.tmp")
        try {
            FileOutputStream(temporary).use { output ->
                output.write(encoded)
                output.fd.sync()
            }
            checkpoint(VaultWriteCheckpoint.TEMPORARY_SYNCED)
            session.commitWhileActive {
                // Missing configured storage is a failure, never a new vault.
                check(file.isFile) { "The configured encrypted vault is unavailable" }
                try {
                    Files.move(
                        temporary.toPath(), file.toPath(),
                        StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING,
                    )
                    checkpoint(VaultWriteCheckpoint.SNAPSHOT_RENAMED)
                    directorySync.sync(parent)
                    checkpoint(VaultWriteCheckpoint.DIRECTORY_SYNCED)
                } catch (error: AtomicMoveNotSupportedException) {
                    // Never degrade credential writes to a non-atomic replacement.
                    throw error
                } catch (error: Exception) {
                    // The move may have completed. Keep the authenticated file;
                    // do not delete it, roll it back, or promise unchanged data.
                    throw VaultWriteUncertainException(error)
                }
            }
        } finally {
            encoded.fill(0)
            if (temporary.exists()) temporary.delete()
        }
    }

    companion object {
        private val monitors = mutableMapOf<String, WeakReference<Any>>()
        private fun monitorFor(file: File): Any = synchronized(monitors) {
            monitors.entries.removeAll { it.value.get() == null }
            val path = file.absoluteFile.normalize().path
            monitors[path]?.get() ?: Any().also { monitors[path] = WeakReference(it) }
        }
        private val ASSOCIATED_DATA = "PasskeyCompass.local-vault.snapshot.v1".encodeToByteArray()

        /** Explicit first-run initialization. It never opens or overwrites an existing vault. */
        fun createNew(
            file: File,
            session: VaultSession,
            entries: List<VaultEntry> = emptyList(),
            directorySync: DirectorySync = DirectorySync.Android,
            checkpoint: (VaultWriteCheckpoint) -> Unit = {},
        ): EncryptedVaultRepository {
            val parent = file.parentFile ?: error("Vault file must have a parent directory")
            require(parent.isDirectory) { "Vault directory is unavailable" }
            val repository = EncryptedVaultRepository(file, session, directorySync = directorySync, checkpoint = checkpoint)
            // CREATE_NEW claims the path exclusively. If interrupted, a blank
            // file is invalid and will fail closed on the next launch.
            session.commitWhileActive { Files.createFile(file.toPath()) }
            try {
                session.withKey { repository.writeEntries(it, entries) }
                return repository
            } catch (error: Exception) {
                if (error !is VaultWriteUncertainException) file.delete()
                throw error
            }
        }
    }
}
