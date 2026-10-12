package com.passkeycompass.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.passkeycompass.core.security.session.VaultSession
import com.passkeycompass.data.backup.BackupRestoreService
import com.passkeycompass.data.backup.PortableBackupService
import com.passkeycompass.data.backup.RecoveryCoverage
import com.passkeycompass.data.backup.RecoveryMetadataStore
import com.passkeycompass.data.vault.LocalVaultStorage
import com.passkeycompass.data.vault.RestoreGeneration
import com.passkeycompass.data.vault.VaultBinding
import com.passkeycompass.data.vault.VaultCleanupController
import com.passkeycompass.data.vault.VaultKeyAliases
import com.passkeycompass.domain.vault.VaultEntry
import com.passkeycompass.domain.vault.VaultEntryId
import java.io.File
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Real Android files/atomic moves/fsync; aliases and envelope proof are synthetic, not phone authentication. */
@RunWith(AndroidJUnit4::class)
class RecoveryReadinessInstrumentedTest {
    @Test
    fun checkedKitReopensAndCleanupPreservesTheActiveGeneration() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val root = File(context.noBackupFilesDir, "instrumented-readiness-${UUID.randomUUID()}")
        val oldSession = VaultSession.open(ByteArray(32) { 7 })
        val newSession = VaultSession.open(ByteArray(32) { 8 })
        val secret = ByteArray(32) { 9 }
        var plaintext: ByteArray? = null
        try {
            assertTrue(root.mkdir())
            val storage = LocalVaultStorage(root)
            storage.initializeNew(oldSession)
            val entry = VaultEntry(VaultEntryId("synthetic"), "Synthetic account", "fake-user", "fake-password", "fake-note", 1_000, 1_000)
            val oldRepository = storage.open(oldSession)
            oldRepository.save(entry)
            val envelope = ByteArray(66) { 1 }
            root.resolve("device-vault-key-envelope.v1").writeBytes(envelope)
            val backup = PortableBackupService(oldRepository).createBackup(secret)
            val snapshot = BackupRestoreService().openSnapshot(backup, secret).also { plaintext = it }
            val target = storage.generations.captureTarget()
            val stage = storage.generations.stage(RestoreGeneration.create(), snapshot, newSession, envelope)
            storage.generations.activate(stage, target, true, newSession)
            val binding = storage.activeBinding()
            storage.recordAuthenticatedEnvelope(newSession, binding, VaultBinding.envelopeDigest(envelope))
            val repository = storage.open(newSession)
            val source = PortableBackupService(repository)
            assertEquals(RecoveryCoverage.NOT_CHECKED, source.readiness().coverage)
            val kit = source.createKit(secret)
            assertEquals(RecoveryCoverage.NOT_CHECKED, source.readiness().coverage)
            assertEquals(RecoveryCoverage.CURRENT, source.confirmKit(kit.receipt!!, kit.encryptedBackup, secret).coverage)

            val reopened = LocalVaultStorage(root)
            reopened.recordAuthenticatedEnvelope(newSession, reopened.activeBinding(), VaultBinding.envelopeDigest(envelope))
            val reopenedRepository = reopened.open(newSession)
            val metadata = RecoveryMetadataStore(reopenedRepository)
            assertEquals(RecoveryCoverage.CURRENT, metadata.readiness().coverage)
            val ciphertext = binding.snapshotFile.readBytes()
            val aliases = object : VaultKeyAliases {
                val values = mutableSetOf(binding.keyAlias, VaultBinding.LEGACY_KEY_ALIAS)
                override fun aliases() = values.toSet()
                override fun delete(alias: String) { values.remove(alias) }
            }
            val cleanup = VaultCleanupController(reopenedRepository, reopened.generations, metadata, aliases)
            val plan = cleanup.inspect()
            assertEquals(1, plan.oldVaultCopies)
            assertEquals(0, cleanup.remove(plan).failedGroups)
            assertFalse(root.resolve("vault.snapshot.v1").exists())
            assertTrue(binding.keyAlias in aliases.values)
            assertFalse(VaultBinding.LEGACY_KEY_ALIAS in aliases.values)
            assertArrayEquals(ciphertext, binding.snapshotFile.readBytes())
            assertEquals(entry, reopenedRepository.get(entry.id))
            reopenedRepository.save(entry.copy(notes = "changed synthetic note"))
            assertEquals(RecoveryCoverage.STALE, metadata.readiness().coverage)
        } finally {
            plaintext?.fill(0)
            secret.fill(0)
            oldSession.close()
            newSession.close()
            root.deleteRecursively()
        }
    }
}
