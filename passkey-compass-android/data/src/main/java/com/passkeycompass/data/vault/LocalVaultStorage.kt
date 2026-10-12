package com.passkeycompass.data.vault

import com.passkeycompass.core.security.session.VaultSession
import com.passkeycompass.domain.UnlockMethod
import java.io.File
import java.util.WeakHashMap

/** Composition boundary for a single no-backup local vault. It retains no keys or session. */
class LocalVaultStorage(private val directory: File, private val directorySync: DirectorySync = DirectorySync.Android) {
    val generations = VaultGenerationStorage(directory, directorySync)
    private val proofs = WeakHashMap<VaultSession, Pair<VaultBinding, String>>()
    fun activeBinding(): VaultBinding = generations.activeBinding()
    fun preferredUnlockMethod() = try {
        UnlockPreferenceStore().read(activeBinding())
    } catch (_: Exception) { UnlockMethod.BIOMETRIC }

    /** Only a session that authenticated this selected envelope may remember a new prompt. */
    fun rememberUnlockMethod(session: VaultSession, method: UnlockMethod) = generations.exclusive {
        val binding = activeBinding()
        val proof = synchronized(proofs) { proofs[session] }
        check(proof?.first == binding) { "Prompt preference requires current envelope authorization" }
        session.commitWhileActive {
            UnlockPreferenceStore(DirectorySync(generations::syncDirectory)).write(binding, method)
        }
    }
    private val file: File get() = activeBinding().snapshotFile

    fun exists(): Boolean = file.isFile

    fun initializeNew(session: VaultSession) {
        EncryptedVaultRepository.createNew(file, session, directorySync = directorySync)
    }

    /** Removes only an uncommitted empty-vault initialization after setup fails. */
    fun discardUncommittedInitialization() {
        file.delete()
    }

    fun recordAuthenticatedEnvelope(session: VaultSession, binding: VaultBinding, digest: String) {
        check(activeBinding() == binding && !session.isClosed)
        synchronized(proofs) { proofs[session] = binding to digest }
    }

    fun open(session: VaultSession): EncryptedVaultRepository {
        val binding = activeBinding()
        val proof = synchronized(proofs) { proofs[session]?.takeIf { it.first == binding }?.second }
        return EncryptedVaultRepository(binding.snapshotFile, session, proof, directorySync)
    }

    fun validate(session: VaultSession) {
        EncryptedVaultRepository(file, session).validate()
    }
}
