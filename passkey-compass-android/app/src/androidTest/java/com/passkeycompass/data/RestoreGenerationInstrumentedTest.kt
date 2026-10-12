package com.passkeycompass.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.passkeycompass.core.security.session.VaultSession
import com.passkeycompass.data.backup.BackupRestoreService
import com.passkeycompass.data.backup.PortableBackupService
import com.passkeycompass.data.vault.LocalVaultStorage
import com.passkeycompass.data.vault.RestoreGeneration
import com.passkeycompass.domain.vault.VaultEntry
import com.passkeycompass.domain.vault.VaultEntryId
import java.io.File
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Real Android directory fsync/atomic selection; key-envelope fixtures are synthetic, not Keystore authentication. */
@RunWith(AndroidJUnit4::class)
class RestoreGenerationInstrumentedTest {
    @Test
    fun encryptedGenerationActivationRetainsLegacyFiles() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val directory = File(context.noBackupFilesDir, "instrumented-restore-${UUID.randomUUID()}")
        val oldSession = VaultSession.open(ByteArray(32) { 7 })
        val freshSession = VaultSession.open(ByteArray(32) { 8 })
        val recoverySecret = ByteArray(32) { 9 }
        var snapshot: ByteArray? = null
        try {
            assertTrue(directory.mkdir())
            val storage = LocalVaultStorage(directory)
            storage.initializeNew(oldSession)
            val entry = VaultEntry(VaultEntryId("synthetic-restore"), "Synthetic restore", "fake-user", "fake-password", "fake-note", 1_000, 1_000)
            storage.open(oldSession).save(entry)
            val legacyCiphertext = directory.resolve("vault.snapshot.v1").readBytes()
            val encoded = PortableBackupService(storage.open(oldSession)).createBackup(recoverySecret)
            val restored = BackupRestoreService().openSnapshot(encoded, recoverySecret).also { snapshot = it }
            val target = storage.generations.captureTarget()
            val stage = storage.generations.stage(RestoreGeneration.create(), restored, freshSession, ByteArray(66) { 1 })
            storage.generations.activate(stage, target, true, freshSession)
            val restarted = LocalVaultStorage(directory)
            assertEquals(stage.generation.id, restarted.activeBinding().generationId)
            assertEquals(entry, restarted.open(freshSession).get(entry.id))
            assertArrayEquals(legacyCiphertext, directory.resolve("vault.snapshot.v1").readBytes())
        } finally {
            snapshot?.fill(0)
            recoverySecret.fill(0)
            oldSession.close()
            freshSession.close()
            directory.deleteRecursively()
        }
    }
}
