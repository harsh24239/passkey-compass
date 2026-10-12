package com.passkeycompass.data.vault

import com.passkeycompass.data.backup.RecoveryMetadataStore
import java.io.File
import java.nio.file.Files
import java.nio.file.LinkOption
import java.util.concurrent.CancellationException

interface VaultKeyAliases {
    fun aliases(): Set<String>
    /** Must throw if the alias could not be removed. No raw key access. */
    fun delete(alias: String)
}

class CleanupNotReadyException : IllegalStateException("A current checked kit and authenticated unlock are required")
class CleanupChangedException : IllegalStateException("Cleanup inventory changed; review again")

class VaultEraseException(message: String, cause: Throwable? = null) : IllegalStateException(message, cause)

internal class CleanupCandidate(val directory: File?, val files: List<File>, val alias: String?, val legacy: Boolean = false)
class CleanupPlan internal constructor(
    val oldVaultCopies: Int,
    val obsoleteKeys: Int,
    val temporaryFiles: Int,
    val preservedItems: Int,
    internal val binding: VaultBinding,
    internal val revision: String,
    internal val fingerprint: String,
    internal val candidates: List<CleanupCandidate>,
) {
    val hasRemovableItems get() = candidates.isNotEmpty()
    override fun toString() = "CleanupPlan(copies=$oldVaultCopies, keys=$obsoleteKeys, details=<redacted>)"
}
data class CleanupResult(val removedGroups: Int, val failedGroups: Int, val removedKeys: Int)
interface VaultCleanup {
    fun inspect(): CleanupPlan
    fun remove(plan: CleanupPlan, checkCancelled: () -> Unit = {}): CleanupResult
}

/**
 * Destructive local-vault reset. It never receives or traverses a user-selected
 * backup URI: external .pcbak files are outside this boundary and are preserved.
 */
class VaultEraseController(
    private val generations: VaultGenerationStorage,
    private val keys: VaultKeyAliases,
    private val directorySync: DirectorySync = DirectorySync.Android,
) {
    fun erase() = generations.exclusive {
        val root = generations.storageRoot
        val generationDirectory = root.resolve("vault-generations")
        try {
            validateTree(generationDirectory)
            val aliases = keys.aliases().filter(::isPasskeyAlias)

            // Remove device keys before files so a partial filesystem failure cannot
            // leave the local ciphertext decryptable by the old device key.
            aliases.forEach(keys::delete)

            root.listFiles().orEmpty()
                .filter { it.name in ROOT_FILES || ROOT_TEMPORARIES.any { pattern -> pattern.matches(it.name) } }
                .forEach { it.deleteIfOwnedFile() }
            deleteTree(generationDirectory)
            directorySync.sync(root)
        } catch (error: Exception) {
            throw if (error is VaultEraseException) error
            else VaultEraseException("The local vault could not be erased completely", error)
        }
    }

    private fun validateTree(entry: File) {
        if (!Files.exists(entry.toPath(), LinkOption.NOFOLLOW_LINKS)) return
        if (Files.isSymbolicLink(entry.toPath())) throw VaultEraseException("Refusing to erase a symbolic-link vault path")
        if (entry.isDirectory) {
            Files.newDirectoryStream(entry.toPath()).use { stream -> stream.forEach { validateTree(it.toFile()) } }
        } else if (!entry.isFile) {
            throw VaultEraseException("Refusing to erase an unexpected vault path")
        }
    }

    private fun File.deleteIfOwnedFile() {
        if (!Files.exists(toPath(), LinkOption.NOFOLLOW_LINKS)) return
        if (Files.isSymbolicLink(toPath()) || !isFile) throw VaultEraseException("Refusing to erase an unexpected vault path")
        Files.delete(toPath())
    }

    private fun deleteTree(entry: File) {
        if (!Files.exists(entry.toPath(), LinkOption.NOFOLLOW_LINKS)) return
        if (entry.isDirectory) {
            Files.newDirectoryStream(entry.toPath()).use { stream -> stream.forEach { deleteTree(it.toFile()) } }
        }
        Files.delete(entry.toPath())
    }

    private fun isPasskeyAlias(alias: String) = alias == VaultBinding.LEGACY_KEY_ALIAS || RESTORE_ALIAS.matches(alias)

    private companion object {
        private val RESTORE_ALIAS = Regex("passkey_compass_restore_[0-9a-f]{32}_v1")
        private val ROOT_TEMPORARIES = setOf(
            Regex("\\.active-vault-generation\\.v1\\.[0-9a-f]{32}\\.tmp"),
            Regex("\\.vault\\.snapshot\\.v1\\.[0-9a-f-]{36}\\.tmp"),
            Regex("\\.recovery-check\\.v1\\.[0-9a-f-]{36}\\.tmp"),
            Regex("\\.unlock-preference\\.v1\\.[0-9a-f-]{36}\\.tmp"),
        )
        private val ROOT_FILES = setOf(
            VaultGenerationStorage.POINTER_FILE,
            "vault.snapshot.v1",
            "device-vault-key-envelope.v1",
            RecoveryMetadataStore.FILE_NAME,
            UnlockPreferenceStore.FILE_NAME,
            "device-unlock-marker.v1",
        )
    }
}

/** Explicit removal of reviewed inactive storage. Never selects a generation or traverses symlinks. */
class VaultCleanupController(
    private val repository: EncryptedVaultRepository,
    private val generations: VaultGenerationStorage,
    private val metadata: RecoveryMetadataStore,
    private val keys: VaultKeyAliases,
    private val checkpoint: (String) -> Unit = {},
) : VaultCleanup {
    override fun inspect(): CleanupPlan = generations.exclusive {
        repository.withRevision { key, revision ->
            val binding = authorize(key, revision.token)
            val inventory = inventory(binding)
            CleanupPlan(inventory.copies, inventory.keys, inventory.temps, inventory.preserved, binding, revision.token, inventory.fingerprint, inventory.candidates)
        }
    }

    override fun remove(plan: CleanupPlan, checkCancelled: () -> Unit): CleanupResult = generations.exclusive {
        repository.withRevision { key, revision ->
            val binding = authorize(key, revision.token)
            if (binding != plan.binding || revision.token != plan.revision || inventory(binding).fingerprint != plan.fingerprint) throw CleanupChangedException()
            // Settle a previously uncertain selector before destroying rollback copies.
            generations.syncDirectory(binding.directory)
            if (binding.generationId != null) generations.syncDirectory(binding.directory.parentFile!!)
            generations.syncDirectory(generations.storageRoot)
            var removed = 0
            var failed = 0
            var removedKeys = 0
            for (candidate in plan.candidates) {
                checkCancelled()
                if (generations.activeBinding() != binding) throw CleanupChangedException()
                repository.commitWhileActive {
                    checkCancelled()
                    try {
                        candidate.directory?.let { directory ->
                            check(directory.isDirectory && !Files.isSymbolicLink(directory.toPath()))
                            check(children(directory).map { it.name }.toSet() == candidate.files.map { it.name }.toSet())
                        }
                        check(candidate.files.all { !Files.isSymbolicLink(it.toPath()) && (!exists(it) || it.isFile) })
                        candidate.alias?.let { alias ->
                            check(alias != binding.keyAlias) { "Active key cannot be removed" }
                            if (alias in keys.aliases()) {
                                keys.delete(alias)
                                check(alias !in keys.aliases()) { "Key deletion was not confirmed" }
                                removedKeys++
                            }
                        }
                        checkpoint("KEY_REMOVED")
                        // Validate paths again just before one-level removal.
                        candidate.files.forEach { file ->
                            check(!Files.isSymbolicLink(file.toPath()) && (!exists(file) || file.isFile))
                            Files.deleteIfExists(file.toPath())
                        }
                        checkpoint("FILES_REMOVED")
                        if (candidate.directory != null) {
                            generations.syncDirectory(candidate.directory)
                            Files.delete(candidate.directory.toPath()) // Fails if anything unknown appeared.
                            generations.syncDirectory(candidate.directory.parentFile!!)
                        } else {
                            generations.syncDirectory(generations.storageRoot)
                        }
                        checkpoint("DELETION_SYNCED")
                        removed++
                    } catch (error: CancellationException) {
                        throw error
                    } catch (_: Exception) { failed++ }
                }
            }
            CleanupResult(removed, failed, removedKeys)
        }
    }

    private fun authorize(key: ByteArray, revision: String): VaultBinding {
        val binding = generations.activeBinding()
        require(binding.directory.isDirectory && !Files.isSymbolicLink(binding.directory.toPath()))
        require(binding.snapshotFile.isFile && !Files.isSymbolicLink(binding.snapshotFile.toPath()))
        if (binding.snapshotFile.absoluteFile != repository.storageFile.absoluteFile) throw CleanupChangedException()
        val expected = repository.authenticatedEnvelopeDigest ?: throw CleanupNotReadyException()
        require(binding.envelopeFile.isFile && !Files.isSymbolicLink(binding.envelopeFile.toPath()))
        val actual = binding.envelopeFile.inputStream().use { input ->
            val bytes = ByteArray(67)
            var total = 0
            while (total < bytes.size) {
                val count = input.read(bytes, total, bytes.size - total)
                if (count < 0) break
                check(count > 0)
                total += count
            }
            require(total == 66 && bytes[0] == 1.toByte())
            VaultBinding.envelopeDigest(bytes.copyOf(total))
        }
        if (actual != expected) throw CleanupChangedException()
        try { metadata.requireCurrent(key, revision) } catch (_: Exception) { throw CleanupNotReadyException() }
        return binding
    }

    private class Inventory(val candidates: List<CleanupCandidate>, val copies: Int, val keys: Int, val temps: Int, val preserved: Int, val fingerprint: String)
    private fun inventory(active: VaultBinding): Inventory {
        val root = generations.storageRoot
        val directory = root.resolve("vault-generations")
        val aliases = keys.aliases()
        require(aliases.size <= MAX_ITEMS)
        if (active.keyAlias !in aliases) throw CleanupNotReadyException()
        val candidates = mutableListOf<CleanupCandidate>()
        val knownDirectories = mutableSetOf<String>()
        val entries = mutableListOf<File>()
        var copies = 0
        var temps = 0
        var preserved = 0
        if (exists(directory)) {
            require(directory.isDirectory && !Files.isSymbolicLink(directory.toPath()))
            children(directory).forEach { folder ->
                entries += folder
                if (!ID.matches(folder.name)) { preserved++; return@forEach }
                knownDirectories += folder.name
                if (folder.name == active.generationId) return@forEach
                if (!folder.isDirectory || Files.isSymbolicLink(folder.toPath())) { preserved++; return@forEach }
                val files = children(folder)
                entries += files
                require(entries.size <= MAX_ITEMS) { "Inventory exceeds supported bound" }
                if (files.any { !it.isFile || Files.isSymbolicLink(it.toPath()) || !recognized(it.name) }) { preserved++; return@forEach }
                val alias = "passkey_compass_restore_${folder.name}_v1".takeIf { it in aliases }
                candidates += CleanupCandidate(folder, files, alias)
                copies++
            }
        }
        if (active.generationId != null) {
            val legacy = LEGACY_FILES.map(root::resolve).filter(::exists)
            entries += legacy
            if (legacy.any { !it.isFile || Files.isSymbolicLink(it.toPath()) }) preserved++ else {
                val alias = VaultBinding.LEGACY_KEY_ALIAS.takeIf { it in aliases }
                if (legacy.isNotEmpty() || alias != null) {
                    candidates += CleanupCandidate(null, legacy, alias, legacy = true)
                    copies += if (legacy.isNotEmpty()) 1 else 0
                }
            }
        }
        aliases.sorted().forEach { alias ->
            val match = ALIAS.matchEntire(alias) ?: return@forEach
            if (alias != active.keyAlias && match.groupValues[1] !in knownDirectories) candidates += CleanupCandidate(null, emptyList(), alias)
        }
        children(root).filter { POINTER_TEMP.matches(it.name) }.forEach { file ->
            entries += file
            val id = POINTER_TEMP.matchEntire(file.name)!!.groupValues[1]
            if (id == active.generationId || !file.isFile || Files.isSymbolicLink(file.toPath())) preserved++ else {
                candidates += CleanupCandidate(null, listOf(file), null)
                temps++
            }
        }
        require(candidates.size <= MAX_ITEMS && entries.size <= MAX_ITEMS)
        val fingerprint = buildString {
            append(active.generationId ?: "legacy")
            aliases.sorted().forEach { append("|key:").append(it) }
            entries.sortedBy { it.path }.forEach { append("|file:").append(it.path).append(':').append(it.length()).append(':').append(it.lastModified()).append(':').append(Files.isSymbolicLink(it.toPath())) }
        }.encodeToByteArray().let(RecoveryMetadataStore::digest)
        return Inventory(candidates, copies, candidates.count { it.alias != null }, temps, preserved, fingerprint)
    }

    private fun children(directory: File): List<File> {
        val result = mutableListOf<File>()
        Files.newDirectoryStream(directory.toPath()).use { stream ->
            for (path in stream) {
                require(result.size < MAX_ITEMS) { "Inventory exceeds supported bound" }
                result += path.toFile()
            }
        }
        return result
    }
    private fun exists(file: File) = Files.exists(file.toPath(), LinkOption.NOFOLLOW_LINKS)
    private fun recognized(name: String) = name in GENERATION_FILES || SNAPSHOT_TEMP.matches(name) || METADATA_TEMP.matches(name) || PREFERENCE_TEMP.matches(name)

    companion object {
        private const val MAX_ITEMS = 1024
        private val ID = Regex("[0-9a-f]{32}")
        private val ALIAS = Regex("passkey_compass_restore_([0-9a-f]{32})_v1")
        private val POINTER_TEMP = Regex("\\.active-vault-generation\\.v1\\.([0-9a-f]{32})\\.tmp")
        private val SNAPSHOT_TEMP = Regex("\\.vault\\.snapshot\\.v1\\.[0-9a-f-]{36}\\.tmp")
        private val METADATA_TEMP = Regex("\\.recovery-check\\.v1\\.[0-9a-f-]{36}\\.tmp")
        private val PREFERENCE_TEMP = Regex("\\.unlock-preference\\.v1\\.[0-9a-f-]{36}\\.tmp")
        private val GENERATION_FILES = setOf("vault.snapshot.v1", "device-vault-key-envelope.v1", RecoveryMetadataStore.FILE_NAME, UnlockPreferenceStore.FILE_NAME)
        private val LEGACY_FILES = GENERATION_FILES + "device-unlock-marker.v1"
    }
}
