package com.passkeycompass.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.passkeycompass.core.security.session.VaultSession
import com.passkeycompass.data.vault.LocalVaultStorage
import com.passkeycompass.domain.vault.VaultEntry
import com.passkeycompass.domain.vault.VaultEntryId
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class LocalVaultStorageInstrumentedTest {
    @Test
    fun privateStoragePersistsEncryptedCrudData() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val directory = File(context.noBackupFilesDir, "instrumented-vault-${UUID.randomUUID()}")
        val session = VaultSession.open(ByteArray(VaultSession.KEY_BYTES) { (it + 9).toByte() })
        try {
            assertTrue(directory.mkdir())
            val storage = LocalVaultStorage(directory)
            storage.initializeNew(session)
            val repository = storage.open(session)
            val entry = VaultEntry(
                id = VaultEntryId("instrumented-entry"),
                title = "Synthetic Android Test",
                username = "synthetic-user",
                password = "synthetic-password",
                notes = "synthetic note",
                createdAtEpochMillis = 1_000,
                updatedAtEpochMillis = 1_000,
            )

            repository.save(entry)

            assertEquals(entry, repository.get(entry.id))
            assertEquals(listOf(entry.id), repository.listSummaries().map { it.id })
            val encoded = File(directory, "vault.snapshot.v1").readBytes().decodeToString()
            assertFalse(encoded.contains("synthetic-password"))
            assertTrue(storage.exists())
        } finally {
            session.close()
            directory.deleteRecursively()
        }
    }
}
