package com.passkeycompass.data.backup.practice

import com.passkeycompass.core.crypto.RecoveryKeyCodec
import com.passkeycompass.data.backup.PortableBackupContainer
import com.passkeycompass.data.vault.VaultSnapshotCodec
import com.passkeycompass.domain.vault.VaultEntry
import com.passkeycompass.domain.vault.VaultEntryId

/** A supplied tutorial kit, never a document selected by the user or a local-vault export. */
class SamplePracticeKit internal constructor(
    val encryptedBackup: ByteArray,
    sampleKey: String,
) : AutoCloseable {
    private var keyDisplay: String? = sampleKey

    /** The generated display is transferred once, not retained for input comparison. */
    fun consumeKeyDisplay(): String? = keyDisplay.also { keyDisplay = null }

    override fun close() {
        keyDisplay = null
        encryptedBackup.fill(0)
    }

    override fun toString() = "SamplePracticeKit(<redacted>)"
}

fun interface SamplePracticeSource {
    fun createSample(): SamplePracticeKit
}

/** No repository, session, Context, provider, path, metadata or activation dependency. */
class SamplePracticeBackup : SamplePracticeSource {
    override fun createSample(): SamplePracticeKit {
        val material = RecoveryKeyCodec.generate()
        try {
            val snapshot = VaultSnapshotCodec.encode(sampleEntries())
            try {
                val secret = material.copySecret()
                try {
                    return SamplePracticeKit(PortableBackupContainer.create(snapshot, secret), material.display)
                } finally { secret.fill(0) }
            } finally { snapshot.fill(0) }
        } finally { material.close() }
    }

    private fun sampleEntries() = listOf(
        VaultEntry(VaultEntryId("practice-mail"), "Sample mail", "learner@example.test",
            "fake-mail-password-for-practice", "Synthetic tutorial account. Not a real login.", 1_000, 1_000),
        VaultEntry(VaultEntryId("practice-shopping"), "Sample shopping", "sample-shop-user",
            "fake-shop-password-for-practice", "Synthetic tutorial account. Not a real login.", 1_000, 1_000),
    )

    companion object {
        const val FILE_NAME = "Practice-backup.pcbak"
        const val ACCOUNT_COUNT = 2
    }
}
