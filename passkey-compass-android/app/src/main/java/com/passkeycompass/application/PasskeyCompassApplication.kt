package com.passkeycompass.application

import android.app.Application
import com.passkeycompass.core.security.session.VaultSession
import com.passkeycompass.data.vault.LocalVaultStorage
import com.passkeycompass.data.vault.EncryptedVaultRepository
import com.passkeycompass.data.backup.BackupDocumentWriter
import com.passkeycompass.data.backup.BackupDocumentReader
import com.passkeycompass.security.clipboard.SensitiveClipboard
import com.passkeycompass.security.preferences.AutoLockPreferences
import com.passkeycompass.security.keystore.AndroidVaultKeyAliases
import com.passkeycompass.data.vault.VaultCleanupController
import com.passkeycompass.data.vault.VaultEraseController
import com.passkeycompass.data.backup.RecoveryMetadataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Instrumentation can supply isolated composition roots through subclassing;
// the production application has no intent/configuration switch for test storage.
open class PasskeyCompassApplication : Application() {
    open val localVaultStorage by lazy { LocalVaultStorage(noBackupFilesDir) }
    open val autoLockPreferences by lazy { AutoLockPreferences(this) }
    val sensitiveClipboard by lazy { SensitiveClipboard(this) }
    val backupDocumentWriter by lazy { BackupDocumentWriter(contentResolver) }
    val backupDocumentReader by lazy { BackupDocumentReader(contentResolver) }
    private val vaultKeyAliases by lazy { AndroidVaultKeyAliases() }
    open fun createVaultCleanup(repository: EncryptedVaultRepository) =
        VaultCleanupController(repository, localVaultStorage.generations, RecoveryMetadataStore(repository), vaultKeyAliases)
    /**
     * Creates a repository only for an already authorized in-memory session.
     * The session owns the key lifetime; this application object never stores a
     * raw vault key or an unlocked repository between authentication sessions.
     */
    fun createVaultRepository(session: VaultSession): EncryptedVaultRepository =
        localVaultStorage.open(session)

    suspend fun eraseLocalVault() {
        withContext(Dispatchers.IO) {
            VaultEraseController(localVaultStorage.generations, vaultKeyAliases).erase()
            autoLockPreferences.clear()
        }
        sensitiveClipboard.clearIfOwned()
    }
}
