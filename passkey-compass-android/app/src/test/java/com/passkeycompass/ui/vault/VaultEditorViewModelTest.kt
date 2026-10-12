package com.passkeycompass.ui.vault

import com.passkeycompass.core.security.session.VaultSession
import com.passkeycompass.data.vault.DirectorySync
import com.passkeycompass.data.vault.EncryptedVaultRepository
import com.passkeycompass.domain.vault.VaultEntry
import com.passkeycompass.domain.vault.VaultEntryId
import java.io.IOException
import java.nio.file.Files
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class VaultEditorViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    @Before fun setup() { Dispatchers.setMain(dispatcher) }
    @After fun teardown() { Dispatchers.resetMain() }

    @Test
    fun `uncertain save does not invoke success or promise that data is unchanged`() = runTest(dispatcher.scheduler) {
        Fixture().use { f ->
            val model = VaultEditorViewModel(f.failingRepository, dispatcher)
            model.beginDetail(f.entry.id)
            runCurrent()
            model.beginEdit()
            model.setPassword("fake-updated-password")
            var saved = false
            model.save { saved = true }
            runCurrent()
            assertFalse(saved)
            assertFalse(model.state.value.isSaving)
            assertTrue(model.state.value.errorMessage!!.contains("may have completed"))
            assertTrue(model.state.value.errorMessage!!.contains("Lock and unlock"))
            assertFalse(model.state.value.errorMessage!!.contains("fake-updated-password"))
            assertEquals("fake-updated-password", f.reopened.get(f.entry.id)!!.password)
            model.clear()
        }
    }

    @Test
    fun `uncertain delete instructs checking the vault instead of claiming unchanged data`() = runTest(dispatcher.scheduler) {
        Fixture().use { f ->
            val model = VaultEditorViewModel(f.failingRepository, dispatcher)
            model.beginDetail(f.entry.id)
            runCurrent()
            var deleted = false
            model.delete { deleted = true }
            runCurrent()
            assertFalse(deleted)
            assertFalse(model.state.value.isSaving)
            assertTrue(model.state.value.errorMessage!!.contains("may have completed"))
            assertNull(f.reopened.get(f.entry.id))
            model.clear()
        }
    }

    private class Fixture : AutoCloseable {
        val root = Files.createTempDirectory("vault-editor-durability-test").toFile()
        val session = VaultSession.open(ByteArray(32) { 7 })
        val file = root.resolve("vault.snapshot.v1")
        val entry = VaultEntry(VaultEntryId("synthetic"), "Synthetic", "fake-user", "fake-password", "fake-note", 1_000, 1_000)
        init { EncryptedVaultRepository.createNew(file, session, listOf(entry), DirectorySync { }) }
        val failingRepository = EncryptedVaultRepository(file, session, directorySync = DirectorySync { throw IOException("Synthetic directory sync failure") })
        val reopened = EncryptedVaultRepository(file, session)
        override fun close() { session.close(); root.deleteRecursively() }
    }
}
