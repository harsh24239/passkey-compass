package com.passkeycompass.data.backup

import com.passkeycompass.core.crypto.RecoveryKeyCodec
import com.passkeycompass.data.vault.EncryptedVaultRepository
import com.passkeycompass.data.vault.VaultSnapshotCodec
import com.passkeycompass.domain.vault.VaultEntry
import com.passkeycompass.domain.vault.VaultEntrySummary

fun interface BackupKitSource {
    fun createBackup(recoverySecret: ByteArray): ByteArray
    fun createKit(recoverySecret: ByteArray): PreparedBackup = PreparedBackup(createBackup(recoverySecret))
}

/**
 * Bridges the authorized local repository and the portable container.
 * Storage Access Framework and recovery activation belong above this boundary.
 */
class PortableBackupService(
    private val repository: EncryptedVaultRepository,
    private val metadata: RecoveryMetadataStore = RecoveryMetadataStore(repository),
) : BackupKitSource, RecoveryKitTracker {
    override fun createBackup(recoverySecret: ByteArray): ByteArray = createKit(recoverySecret).encryptedBackup

    override fun createKit(recoverySecret: ByteArray): PreparedBackup {
        require(recoverySecret.size == RecoveryKeyCodec.KEY_BYTES) { "Recovery secret is invalid" }
        val export = repository.exportWithRevision()
        return try {
            val encoded = PortableBackupContainer.create(export.snapshot, recoverySecret)
            val epoch = PortableBackupContainer.inspect(encoded).recoveryEpoch
            PreparedBackup(encoded, BackupExportReceipt(export.revision, epoch, RecoveryMetadataStore.digest(encoded), export.accountCount))
        } finally {
            export.snapshot.fill(0)
        }
    }

    override fun readiness(): RecoveryReadiness = metadata.readiness()

    override fun confirmKit(receipt: BackupExportReceipt, encoded: ByteArray, recoverySecret: ByteArray, checkCancelled: () -> Unit): RecoveryReadiness {
        checkCancelled()
        require(RecoveryMetadataStore.digest(encoded) == receipt.backupDigest) { "Kit receipt does not match" }
        require(PortableBackupContainer.inspect(encoded).recoveryEpoch == receipt.epoch) { "Kit epoch does not match" }
        require(BackupRestoreService().preview(encoded, recoverySecret).accountCount == receipt.accountCount) { "Kit record count does not match" }
        checkCancelled()
        return metadata.record(receipt, checkCancelled)
    }

    fun restoreEntries(encoded: ByteArray, recoverySecret: ByteArray): List<VaultEntry> {
        val snapshot = PortableBackupContainer.restore(encoded, recoverySecret)
        return VaultSnapshotCodec.decode(snapshot)
    }

    /** Authenticates the complete backup and returns only non-secret preview rows. */
    fun restorePreview(encoded: ByteArray, recoverySecret: ByteArray): List<VaultEntrySummary> =
        restoreEntries(encoded, recoverySecret).map { entry ->
            VaultEntrySummary(
                id = entry.id,
                title = entry.title,
                username = entry.username,
                updatedAtEpochMillis = entry.updatedAtEpochMillis,
            )
        }
}
