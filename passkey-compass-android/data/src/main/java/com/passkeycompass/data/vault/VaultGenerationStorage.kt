package com.passkeycompass.data.vault

import android.system.Os
import android.system.OsConstants
import com.passkeycompass.core.security.session.VaultSession
import com.passkeycompass.domain.UnlockMethod
import java.io.File
import java.io.FileOutputStream
import java.nio.file.Files
import java.nio.file.LinkOption
import java.nio.file.StandardCopyOption
import java.security.MessageDigest
import java.security.SecureRandom

fun interface DirectorySync {
    fun sync(directory: File)

    companion object {
        val Android = DirectorySync { directory ->
            val descriptor = Os.open(directory.path, OsConstants.O_RDONLY, 0)
            try {
                check(OsConstants.S_ISDIR(Os.fstat(descriptor).st_mode)) { "Directory sync requires a directory" }
                Os.fsync(descriptor)
            } finally { Os.close(descriptor) }
        }
    }
}

/** Private storage selection, never supplied by a backup or navigation argument. */
data class VaultBinding(val generationId: String?, val directory: File) {
    val envelopeFile: File get() = directory.resolve("device-vault-key-envelope.v1")
    val snapshotFile: File get() = directory.resolve("vault.snapshot.v1")
    val keyAlias: String get() = generationId?.let { "passkey_compass_restore_${it}_v1" } ?: LEGACY_KEY_ALIAS

    companion object {
        const val LEGACY_KEY_ALIAS = "passkey_compass_device_unlock_v1"
        fun envelopeDigest(encoded: ByteArray): String = MessageDigest.getInstance("SHA-256").digest(encoded).joinToString("") { (it.toInt() and 0xff).toString(16).padStart(2, '0') }
    }
}

@ConsistentCopyVisibility
data class RestoreStorageTarget internal constructor(internal val fingerprint: String, val occupied: Boolean)
class RestoreGeneration private constructor(val id: String) {
    val keyAlias: String get() = "passkey_compass_restore_${id}_v1"

    companion object {
        fun create(): RestoreGeneration {
            val random = ByteArray(16).also(SecureRandom()::nextBytes)
            return RestoreGeneration(random.joinToString("") { "%02x".format(it.toInt() and 0xff) })
        }
    }
}

class StagedRestore internal constructor(val generation: RestoreGeneration, internal val envelopeDigest: ByteArray)

enum class RestoreCheckpoint { SNAPSHOT_WRITTEN, ENVELOPE_WRITTEN, GENERATION_SYNCED, POINTER_SYNCED, POINTER_RENAMED, ACTIVATION_SYNCED }
class RestoreTargetChangedException : IllegalStateException("Local storage changed; confirm the restore target again")
class RestoreActivationUncertainException(cause: Throwable) : IllegalStateException("Activation outcome needs restart verification", cause)

/**
 * Restore generations are unreferenced until one atomic pointer rename. No old
 * files or keys are deleted. Directory sync is required, and pointer publication
 * deliberately has no non-atomic fallback. Valid legacy storage stays in place.
 */
class VaultGenerationStorage(
    private val root: File,
    private val directorySync: DirectorySync = DirectorySync.Android,
    private val checkpoint: (RestoreCheckpoint) -> Unit = {},
) {
    private val monitor = Any()
    private val pointer get() = root.resolve(POINTER_FILE)
    private val generations get() = root.resolve("vault-generations")
    internal val storageRoot get() = root
    internal fun <T> exclusive(block: () -> T): T = synchronized(monitor, block)
    internal fun syncDirectory(directory: File) = directorySync.sync(directory)

    fun activeBinding(): VaultBinding = synchronized(monitor) {
        if (!Files.exists(pointer.toPath(), LinkOption.NOFOLLOW_LINKS)) return@synchronized VaultBinding(null, root)
        require(pointer.isFile && !Files.isSymbolicLink(pointer.toPath())) { "Invalid generation pointer" }
        val bytes = readPrefix(pointer, POINTER_BYTES)
        require(bytes.size == POINTER_BYTES && bytes.copyOfRange(0, 5).contentEquals(MAGIC)) { "Invalid generation pointer" }
        val id = bytes.copyOfRange(5, bytes.size).toString(Charsets.US_ASCII)
        require(ID.matches(id)) { "Invalid generation identifier" }
        val directory = generations.resolve(id)
        require(generations.isDirectory && !Files.isSymbolicLink(generations.toPath())) { "Invalid generations directory" }
        require(directory.isDirectory && !Files.isSymbolicLink(directory.toPath())) { "Active generation is unavailable" }
        VaultBinding(id, directory)
    }

    /** Capture even corrupt storage so an explicitly approved restore can recover it. */
    fun captureTarget(): RestoreStorageTarget = synchronized(monitor) {
        val digest = MessageDigest.getInstance("SHA-256")
        val artifacts = listOf(pointer, root.resolve("vault.snapshot.v1"), root.resolve("device-vault-key-envelope.v1"), root.resolve("device-unlock-marker.v1"))
        artifacts.forEach { file ->
            digest.update("${file.name}:${Files.exists(file.toPath(), LinkOption.NOFOLLOW_LINKS)}:${file.length()}:${file.lastModified()};".encodeToByteArray())
            if (file == pointer && file.isFile && !Files.isSymbolicLink(file.toPath())) {
                digest.update(readPrefix(file, POINTER_BYTES))
            }
        }
        RestoreStorageTarget(digest.digest().joinToString("") { "%02x".format(it.toInt() and 0xff) }, artifacts.any { Files.exists(it.toPath(), LinkOption.NOFOLLOW_LINKS) })
    }

    fun stage(
        generation: RestoreGeneration,
        snapshot: ByteArray,
        session: VaultSession,
        envelope: ByteArray,
        preferredMethod: UnlockMethod = UnlockMethod.BIOMETRIC,
        checkCancelled: () -> Unit = {},
    ): StagedRestore = synchronized(monitor) {
        checkCancelled()
        require(root.isDirectory) { "Private storage is unavailable" }
        if (!generations.exists()) {
            check(generations.mkdir()) { "Could not create generations directory" }
            directorySync.sync(root)
        }
        require(generations.isDirectory && !Files.isSymbolicLink(generations.toPath())) { "Invalid generations directory" }
        val binding = binding(generation)
        check(binding.directory.mkdir()) { "Generation already exists or could not be created" }
        val entries = VaultSnapshotCodec.decode(snapshot.copyOf())
        checkCancelled()
        EncryptedVaultRepository.createNew(binding.snapshotFile, session, entries, directorySync)
        checkpoint(RestoreCheckpoint.SNAPSHOT_WRITTEN)
        checkCancelled()
        require(envelope.size == ENVELOPE_BYTES && envelope[0] == 1.toByte()) { "Invalid wrapped key envelope" }
        writeNewSynced(binding.envelopeFile, envelope)
        val readBack = readPrefix(binding.envelopeFile, ENVELOPE_BYTES)
        check(readBack.contentEquals(envelope)) { "Envelope readback failed" }
        checkpoint(RestoreCheckpoint.ENVELOPE_WRITTEN)
        // The selected generation carries its prompt preference even if the UI callback is lost.
        writeNewSynced(binding.directory.resolve(UnlockPreferenceStore.FILE_NAME), UnlockPreferenceStore.encode(preferredMethod))
        EncryptedVaultRepository(binding.snapshotFile, session).validate()
        checkCancelled()
        directorySync.sync(binding.directory)
        directorySync.sync(generations)
        checkpoint(RestoreCheckpoint.GENERATION_SYNCED)
        StagedRestore(generation, MessageDigest.getInstance("SHA-256").digest(envelope))
    }

    fun activate(
        staged: StagedRestore,
        expected: RestoreStorageTarget,
        replacementConfirmed: Boolean,
        session: VaultSession,
        checkCancelled: () -> Unit = {},
    ) = synchronized(monitor) {
        val generation = staged.generation
        require(!expected.occupied || replacementConfirmed) { "Explicit replacement confirmation required" }
        if (captureTarget() != expected) throw RestoreTargetChangedException()
        val binding = binding(generation)
        check(binding.snapshotFile.isFile && binding.envelopeFile.isFile) { "Staged generation is incomplete" }
        val envelope = readPrefix(binding.envelopeFile, ENVELOPE_BYTES)
        check(envelope.size == ENVELOPE_BYTES && MessageDigest.isEqual(staged.envelopeDigest, MessageDigest.getInstance("SHA-256").digest(envelope))) { "Staged envelope changed" }
        // Re-validate immediately before publication; never select incomplete data.
        EncryptedVaultRepository(binding.snapshotFile, session).validate()
        checkCancelled()
        val temporary = root.resolve(".$POINTER_FILE.${generation.id}.tmp")
        try {
            writeNewSynced(temporary, MAGIC + generation.id.encodeToByteArray())
            checkpoint(RestoreCheckpoint.POINTER_SYNCED)
            checkCancelled()
            session.commitWhileActive {
                if (captureTarget() != expected) throw RestoreTargetChangedException()
                // Cancellation and the commit are ordered by the session key lock.
                // Once the move starts it can finish even if Activity stop begins.
                try {
                    Files.move(temporary.toPath(), pointer.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
                    checkpoint(RestoreCheckpoint.POINTER_RENAMED)
                    directorySync.sync(root)
                    checkpoint(RestoreCheckpoint.ACTIVATION_SYNCED)
                } catch (error: Exception) {
                    // A failed fsync/move may have published the pointer. Retain
                    // BOTH generations and keys; never promise old-vault selection.
                    throw RestoreActivationUncertainException(error)
                }
            }
        } finally {
            runCatching { temporary.delete() } // Cleanup must not mask commit outcome.
        }
    }

    /** Only uncommitted attempt-owned data; callers never discard uncertain activation. */
    fun discard(generation: RestoreGeneration) = synchronized(monitor) {
        val active = activeBinding().generationId // Unreadable selection must not permit deletion.
        check(active != generation.id) { "Cannot discard an active generation" }
        binding(generation).directory.deleteRecursively()
        root.resolve(".$POINTER_FILE.${generation.id}.tmp").delete()
    }

    private fun binding(generation: RestoreGeneration) = VaultBinding(generation.id, generations.resolve(generation.id))

    private fun writeNewSynced(file: File, bytes: ByteArray) {
        Files.createFile(file.toPath())
        FileOutputStream(file).use { output -> output.write(bytes); output.fd.sync() }
    }

    /** Uses API-30-compatible reads, never Java-9 readNBytes/readAllBytes APIs. */
    private fun readPrefix(file: File, limit: Int): ByteArray = file.inputStream().use { input ->
        val buffer = ByteArray(limit + 1)
        var total = 0
        while (total < buffer.size) {
            val count = input.read(buffer, total, buffer.size - total)
            if (count < 0) break
            if (count == 0) {
                val next = input.read()
                if (next < 0) break
                buffer[total++] = next.toByte()
            } else {
                total += count
            }
        }
        buffer.copyOf(total)
    }

    companion object {
        const val POINTER_FILE = "active-vault-generation.v1"
        private const val POINTER_BYTES = 5 + 32
        private const val ENVELOPE_BYTES = 1 + 12 + 37 + 16
        private val MAGIC = byteArrayOf(0x50, 0x43, 0x47, 0x50, 1) // PCGP v1
        private val ID = Regex("[0-9a-f]{32}")
    }
}
