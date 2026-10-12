package com.passkeycompass.data.backup

import com.passkeycompass.data.vault.VaultSnapshotCodec

data class VerifiedBackupPreview(val accountCount: Int, val titles: List<String>) {
    override fun toString(): String = "VerifiedBackupPreview(accountCount=$accountCount, titles=<redacted>)"
}

interface BackupVerifier {
    fun inspect(encoded: ByteArray)
    fun preview(encoded: ByteArray, recoverySecret: ByteArray): VerifiedBackupPreview
}

interface BackupRestoreSource : BackupVerifier {
    /** Fully authenticates/validates again; receiver owns and must clear plaintext. */
    fun openSnapshot(encoded: ByteArray, recoverySecret: ByteArray): ByteArray
}

class InvalidBackupSnapshotException : IllegalArgumentException("Authenticated backup has invalid account data")

/** Independent of the local vault and Keystore: backup + key authorize this preview. */
class BackupRestoreService : BackupRestoreSource {
    override fun inspect(encoded: ByteArray) {
        PortableBackupContainer.inspect(encoded)
    }

    override fun preview(encoded: ByteArray, recoverySecret: ByteArray): VerifiedBackupPreview {
        val snapshot = PortableBackupContainer.restore(encoded, recoverySecret)
        try {
            val entries = try {
                VaultSnapshotCodec.decode(snapshot)
            } catch (_: IllegalArgumentException) {
                throw InvalidBackupSnapshotException()
            }
            // Validate ALL records before returning a bounded summary. No
            // passwords or notes escape this operation.
            return VerifiedBackupPreview(entries.size, entries.take(PREVIEW_TITLE_LIMIT).map { it.title })
        } finally {
            snapshot.fill(0)
        }
    }

    override fun openSnapshot(encoded: ByteArray, recoverySecret: ByteArray): ByteArray {
        val snapshot = PortableBackupContainer.restore(encoded, recoverySecret)
        try {
            VaultSnapshotCodec.decode(snapshot.copyOf())
            return snapshot
        } catch (_: IllegalArgumentException) {
            snapshot.fill(0)
            throw InvalidBackupSnapshotException()
        } catch (error: Exception) {
            snapshot.fill(0)
            throw error
        }
    }

    private companion object {
        const val PREVIEW_TITLE_LIMIT = 20
    }
}
