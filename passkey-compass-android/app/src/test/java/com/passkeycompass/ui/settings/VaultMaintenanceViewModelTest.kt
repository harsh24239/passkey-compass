package com.passkeycompass.ui.settings

import com.passkeycompass.core.security.session.VaultSession
import com.passkeycompass.data.backup.PortableBackupService
import com.passkeycompass.data.backup.RecoveryMetadataStore
import com.passkeycompass.data.vault.CleanupPlan
import com.passkeycompass.data.vault.DirectorySync
import com.passkeycompass.data.vault.EncryptedVaultRepository
import com.passkeycompass.data.vault.VaultBinding
import com.passkeycompass.data.vault.VaultCleanup
import com.passkeycompass.data.vault.VaultCleanupController
import com.passkeycompass.data.vault.VaultGenerationStorage
import com.passkeycompass.data.vault.VaultKeyAliases
import java.nio.file.Files
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.test.resetMain
import org.junit.Before
import org.junit.After
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class VaultMaintenanceViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    @Before fun setup() { Dispatchers.setMain(dispatcher) }
    @After fun teardown() { Dispatchers.resetMain() }

    @Test
    fun `inspection and unchecked confirmation cannot remove keys`() = runTest(dispatcher.scheduler) {
        Fixture().use { f ->
            val model = VaultMaintenanceViewModel(f.cleanup, dispatcher)
            model.review()
            runCurrent()
            assertEquals(1, model.state.value.plan!!.obsoleteKeys)
            model.remove()
            runCurrent()
            assertEquals(0, f.keys.deleted)
            model.confirm(true)
            model.remove()
            model.remove()
            runCurrent()
            assertEquals(1, f.keys.deleted)
            assertEquals(1, model.state.value.result!!.removedKeys)
            assertTrue(VaultBinding.LEGACY_KEY_ALIAS in f.keys.values)
            model.clear()
        }
    }

    @Test
    fun `cancel before worker clears plan and consent without deleting`() = runTest(dispatcher.scheduler) {
        Fixture().use { f ->
            val model = VaultMaintenanceViewModel(f.cleanup, dispatcher)
            model.review()
            runCurrent()
            model.confirm(true)
            model.remove()
            model.clear()
            runCurrent()
            assertEquals(0, f.keys.deleted)
            assertNull(model.state.value.plan)
            assertNull(model.state.value.result)
            assertFalse(model.state.value.confirmed)
        }
    }

    @Test
    fun `late inspection cannot republish a dismissed confirmation`() = runTest(dispatcher.scheduler) {
        Fixture().use { f ->
            lateinit var model: VaultMaintenanceViewModel
            val delayed = object : VaultCleanup {
                override fun inspect(): CleanupPlan = f.cleanup.inspect().also { model.clear() }
                override fun remove(plan: CleanupPlan, checkCancelled: () -> Unit) = f.cleanup.remove(plan, checkCancelled)
            }
            model = VaultMaintenanceViewModel(delayed, dispatcher)
            model.review()
            runCurrent()
            assertNull(model.state.value.plan)
            assertFalse(model.state.value.confirmed)
            assertEquals(0, f.keys.deleted)
        }
    }

    private class Fixture : AutoCloseable {
        val root = Files.createTempDirectory("maintenance-vm-test").toFile()
        val session = VaultSession.open(ByteArray(32) { 7 })
        val envelope = ByteArray(66) { 1 }
        val keys = Keys()
        val cleanup: VaultCleanupController
        init {
            val file = root.resolve("vault.snapshot.v1")
            EncryptedVaultRepository.createNew(file, session, directorySync = DirectorySync { })
            root.resolve("device-vault-key-envelope.v1").writeBytes(envelope)
            // Unit-test proof simulates successful platform envelope authentication.
            val repository = EncryptedVaultRepository(file, session, VaultBinding.envelopeDigest(envelope))
            val metadata = RecoveryMetadataStore(repository, DirectorySync { })
            val source = PortableBackupService(repository, metadata)
            val key = ByteArray(32) { 9 }
            val kit = source.createKit(key)
            source.confirmKit(kit.receipt!!, kit.encryptedBackup, key)
            key.fill(0)
            cleanup = VaultCleanupController(repository, VaultGenerationStorage(root, DirectorySync { }), metadata, keys)
        }
        override fun close() { session.close(); root.deleteRecursively() }
    }
    private class Keys : VaultKeyAliases {
        val values = mutableSetOf(VaultBinding.LEGACY_KEY_ALIAS, "passkey_compass_restore_${"a".repeat(32)}_v1")
        var deleted = 0
        override fun aliases() = values.toSet()
        override fun delete(alias: String) { values.remove(alias); deleted++ }
    }
}
