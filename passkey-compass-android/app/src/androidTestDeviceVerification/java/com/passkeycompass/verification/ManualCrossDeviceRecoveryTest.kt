package com.passkeycompass.verification

import android.os.SystemClock
import android.os.Looper
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.StaleObjectException
import androidx.test.uiautomator.UiDevice
import com.passkeycompass.application.PasskeyCompassApplication
import com.passkeycompass.core.crypto.RecoveryKeyCodec
import com.passkeycompass.core.security.session.VaultSession
import com.passkeycompass.data.backup.PortableBackupContainer
import com.passkeycompass.data.backup.RecoveryCoverage
import com.passkeycompass.data.backup.RecoveryMetadataStore
import com.passkeycompass.domain.VaultAccessState
import com.passkeycompass.domain.vault.VaultEntry
import com.passkeycompass.domain.vault.VaultEntryId
import com.passkeycompass.security.RequiresDisposableCredential
import com.passkeycompass.security.keystore.DeviceUnlockManager
import com.passkeycompass.ui.authentication.AuthenticationScreen
import com.passkeycompass.ui.authentication.AuthenticationViewModel
import com.passkeycompass.ui.recovery.RestoreProblem
import com.passkeycompass.ui.recovery.RestoreStep
import com.passkeycompass.ui.recovery.RestoreViewModel
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestName
import org.junit.runner.RunWith
import java.security.KeyStore
import java.security.MessageDigest

/** Normal real-time Compose frames: deliberately has no Compose test rule/clock. */
@RunWith(AndroidJUnit4::class)
class ManualCrossDeviceRecoveryTest {
    @get:Rule val testName = TestName()
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private val device get() = UiDevice.getInstance(instrumentation)
    private lateinit var app: PasskeyCompassApplication
    private var scenario: ActivityScenario<VerificationActivity>? = null
    private var manager: DeviceUnlockManager? = null
    private var bodyPassed = false
    private var preserveKit = false
    private var sourceRole = false
    private var ownsFixture = false
    private val receiptFile get() = app.noBackupFilesDir.resolve("verification-cross-receipt.json")
    private val marker get() = app.noBackupFilesDir.resolve("verification-owner.v1")

    @Before fun prepare() {
        val arguments = InstrumentationRegistry.getArguments()
        require(arguments.getString("manualAuthentication") == "true" && arguments.getString("syntheticCredentialPin") == null)
        app = instrumentation.targetContext.applicationContext as PasskeyCompassApplication
        VerificationActivity.requireVerificationPackage(app)
        sourceRole = testName.methodName == "createCrossDeviceRecoveryKit"
        scenario = ActivityScenario.launch(VerificationActivity::class.java)
        scenario!!.onActivity {
            manager = DeviceUnlockManager(it, app.localVaultStorage)
            check(manager!!.accessState() == VaultAccessState.NotConfigured) { "Requires an empty owned verification vault" }
        }
        if (marker.exists()) check(marker.readText() == OWNER) else marker.writeText(OWNER)
        ownsFixture = true
        VerificationActivity.resetReport(app)
        updateStage(if (sourceRole) "starting" else "target-ready")
    }

    @After fun cleanupAndPublishResult() {
        try {
            instrumentation.runOnMainSync { manager?.cancelAuthentication() }
            scenario?.close()
            if (!ownsFixture) return
            // Only aliases derived from this owned test package's generation directories.
            val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
            app.noBackupFilesDir.resolve("vault-generations").listFiles().orEmpty().forEach { directory ->
                if (Regex("[0-9a-f]{32}").matches(directory.name)) {
                    val alias = "passkey_compass_restore_${directory.name}_v1"
                    if (store.containsAlias(alias)) store.deleteEntry(alias)
                }
            }
            val keep = if (preserveKit && bodyPassed) setOf(marker, receiptFile, VerificationDocumentsProvider.directory(app)) else setOf(marker)
            app.noBackupFilesDir.listFiles().orEmpty().filter { it !in keep }.forEach { check(it.deleteRecursively()) }
            if (preserveKit && bodyPassed) {
                val receipt = JSONObject(receiptFile.readText())
                val sourceAlias = receipt.getString("sourceAlias")
                // Source setup uses the fixed legacy alias; generation cleanup above
                // only covers aliases derived from vault-generations directories.
                if (store.containsAlias(sourceAlias)) store.deleteEntry(sourceAlias)
                check(!store.containsAlias(sourceAlias))
                check(!app.localVaultStorage.exists() && app.localVaultStorage.activeBinding().generationId == null)
                receipt.put("sourceKeysRemoved", true)
                receiptFile.writeText(receipt.toString())
            } else app.deleteSharedPreferences("verification_documents")
            instrumentation.runOnMainSync { app.sensitiveClipboard.clearIfOwned() }
            // Publish only after assertions AND owned cleanup; available without a live Activity.
            VerificationActivity.report(app).edit()
                .putString("cross_role", if (sourceRole) "source" else "target")
                .putString("cross_result", if (bodyPassed) "passed" else "failed")
                .putString("cross_stage", if (bodyPassed) "complete" else "failed").commit()
        } catch (error: Throwable) {
            if (ownsFixture) VerificationActivity.report(app).edit().putString("cross_result", "failed")
                .putString("cross_stage", "cleanup-failed").commit()
            throw error
        }
    }

    @Test @RequiresDisposableCredential
    fun createCrossDeviceRecoveryKit() {
        // Use the normal authenticated setup session so this source journey needs
        // only setup authentication and the required fresh export authentication.
        // The receiver journey still performs the complete cross-device restore.
        updateStage("source-authentication")
        scenario!!.onActivity { auth().continueSetup(); auth().authenticate(manager!!) }
        waitForAuthentication("source-authentication")
        findText("Your vault")
        updateStage("source-vault-ready")
        val repository = app.createVaultRepository(activeSession())
        val now = System.currentTimeMillis()
        runBlocking {
            val entries = listOf(
                VaultEntry(VaultEntryId.random(), "Cross-device synthetic account", "cross-device@example.test",
                    "fake-cross-device-password", "Synthetic notes for exact second-device comparison", now, now),
                VaultEntry(VaultEntryId.random(), "Cross-device synthetic billing", "billing@example.test",
                    "fake-cross-device-billing", "Synthetic billing notes for exact comparison", now + 1, now + 1),
                VaultEntry(VaultEntryId.random(), "Cross-device synthetic shopping", "shopping@example.test",
                    "fake-cross-device-shopping", "Synthetic shopping notes for exact comparison", now + 2, now + 2),
            )
            for (entry in entries) repository.save(entry)
        }
        val exported = repository.exportSnapshotForBackup()
        val digest = try { sha256(exported) } finally { exported.fill(0) }
        val binding = app.localVaultStorage.activeBinding()
        val sourceCipherDigest = sha256(binding.snapshotFile.readBytes())
        val session = activeSession()
        clickText("Recovery")
        clickText("Make a new recovery kit")
        clickText("Open Android picker")
        chooseRoot()
        click(By.text(java.util.regex.Pattern.compile("(?i)save")))
        waitUntil(15_000) { auth().state.value.screen == AuthenticationScreen.LOCKED }
        assertTrue(session.isClosed)
        updateStage("source-export-unlock")
        unlock(expectVault = false)
        val storedButton = findText("I've stored my recovery key")
        // Exercise real scrolling before the manual pause, keeping the one-time key visible.
        storedButton.visibleBounds.let { check(it.width() > 0 && it.height() > 0) }
        scenario!!.onActivity { it.captureSavedBundle() }
        assertNoLeak()
        updateStage("source-key-display")
        // A hidden button is not confirmation. Wait for authenticated readiness on
        // the NEW session created after the picker, not the revoked source repository.
        waitUntil(600_000) {
            val session = onMain { auth().activeSessionOrNull() }
            session != null && RecoveryMetadataStore(app.createVaultRepository(session)).readiness().coverage == RecoveryCoverage.CURRENT
        }
        assertFalse(device.hasObject(By.text("I've stored my recovery key")))
        val file = VerificationDocumentsProvider.directory(app).listFiles().orEmpty().single { it.extension == "pcbak" }
        val backup = file.readBytes()
        try {
            PortableBackupContainer.inspect(backup)
            assertEquals(binding, app.localVaultStorage.activeBinding())
            assertEquals(sourceCipherDigest, sha256(binding.snapshotFile.readBytes()))
            val counters = app.getSharedPreferences("verification_documents", 0)
            assertTrue(counters.getInt("writes", 0) > 0)
            assertTrue(counters.getInt("reads", 0) > 0)
            receiptFile.writeText(JSONObject().apply {
                put("format", 1); put("fileId", file.name); put("accountCount", 3)
                put("snapshotDigest", digest); put("sourceCiphertextDigest", sourceCipherDigest)
                put("backupDigest", sha256(backup)); put("backupBytes", backup.size)
                put("sourceAlias", binding.keyAlias); put("sourceKeysRemoved", false)
            }.toString())
            VerificationActivity.report(app).edit().putString("cross_backup_digest", sha256(backup)).commit()
        } finally { backup.fill(0) }
        scenario!!.onActivity { it.captureSavedBundle() }
        assertNoLeak()
        preserveKit = true
        bodyPassed = true
    }

    @Test @RequiresDisposableCredential
    fun restoreCrossDeviceRecoveryKit() {
        val incoming = app.noBackupFilesDir.resolve("verification-cross-import")
        val receipt = JSONObject(incoming.resolve("receipt.json").also { check(it.length() in 1..4096) }.readText())
        check(receipt.getInt("format") == 1 && receipt.getBoolean("sourceKeysRemoved"))
        check(receipt.getInt("accountCount") == 3)
        check(Regex("(?:passkey_compass_restore_[0-9a-f]{32}_v1|passkey_compass_device_unlock_v1)").matches(receipt.getString("sourceAlias")))
        for (field in listOf("snapshotDigest", "sourceCiphertextDigest", "backupDigest")) {
            check(Regex("[0-9a-f]{64}").matches(receipt.getString(field)))
        }
        val id = receipt.getString("fileId")
        check(Regex("[0-9a-f]{32}\\.pcbak").matches(id))
        val backup = incoming.resolve("backup.pcbak")
        check(backup.length() == receipt.getLong("backupBytes") && backup.length() in 1..PortableBackupContainer.MAX_FILE_BYTES.toLong())
        assertEquals(receipt.getString("backupDigest"), sha256(backup.readBytes()))
        VerificationActivity.report(app).edit().putString("cross_backup_digest", receipt.getString("backupDigest")).commit()
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        assertFalse(store.containsAlias(receipt.getString("sourceAlias")))
        val document = VerificationDocumentsProvider.directory(app).resolve(id)
        check(backup.renameTo(document))
        app.getSharedPreferences("verification_documents", 0).edit().putString(id, "Cross-device-backup.pcbak").commit()
        clickText("Verify an existing backup")
        chooseRoot()
        clickText("Cross-device-backup.pcbak")
        waitUntil(15_000) { restore().state.value.step == RestoreStep.ENTER_KEY }
        assertNull(auth().activeSessionOrNull())
        assertNull(restore().state.value.preview)
        // Negative verification stays inside the test process; unrelated key is never exported.
        val wrong = RecoveryKeyCodec.generate()
        try { scenario!!.onActivity { restore().setKey(wrong.display); restore().verify() } } finally { wrong.close() }
        waitUntil(15_000) { restore().state.value.problem == RestoreProblem.KEY_OR_FILE_MISMATCH }
        assertNull(restore().state.value.preview)
        assertEquals(VaultAccessState.NotConfigured, manager!!.accessState())
        clickText("Enter the key again")
        findText("Enter your separately stored recovery key")
        updateStage("target-enter-key")
        waitUntil(600_000) { restore().state.value.step == RestoreStep.VERIFIED }
        assertEquals(3, restore().state.value.preview?.accountCount)
        assertTrue(restore().state.value.enteredKey.isEmpty())
        scenario!!.onActivity { it.captureSavedBundle() }
        assertNoLeak()
        clickText("Restore accounts on this phone")
        assertFalse(restore().state.value.requiresReplacement)
        findText("Enter the recovery key again")
        updateStage("target-authorize-restore")
        waitUntil(600_000) { restore().state.value.step == RestoreStep.RESTORED }
        val binding = app.localVaultStorage.activeBinding()
        assertNotEquals(receipt.getString("sourceAlias"), binding.keyAlias)
        assertTrue(store.containsAlias(binding.keyAlias))
        assertFalse(store.containsAlias(receipt.getString("sourceAlias")))
        assertNull(auth().activeSessionOrNull())
        assertTrue(restore().state.value.enteredKey.isEmpty())
        assertNotEquals(receipt.getString("sourceCiphertextDigest"), sha256(binding.snapshotFile.readBytes()))
        clickText("Go to unlock")
        updateStage("target-unlock")
        unlock()
        val repository = app.createVaultRepository(activeSession())
        val exported = repository.exportSnapshotForBackup()
        try { assertEquals("All fields/IDs/timestamps must match source", receipt.getString("snapshotDigest"), sha256(exported)) }
        finally { exported.fill(0) }
        assertEquals(3, runBlocking { repository.listSummaries("").size })
        assertEquals(RecoveryCoverage.NOT_CHECKED, RecoveryMetadataStore(repository).readiness().coverage)
        scenario!!.onActivity { it.captureSavedBundle() }
        assertNoLeak()
        bodyPassed = true
    }

    private fun auth(): AuthenticationViewModel = onMain { ViewModelProvider(checkNotNull(VerificationActivity.current.get()))[AuthenticationViewModel::class.java] }
    private fun restore(): RestoreViewModel = onMain { ViewModelProvider(checkNotNull(VerificationActivity.current.get()))[RestoreViewModel::class.java] }
    private fun activeSession(): VaultSession = onMain { checkNotNull(auth().activeSessionOrNull()) }
    private fun <T> onMain(block: () -> T): T {
        // ActivityScenario callbacks and activeSession() can already be on main.
        if (Looper.myLooper() == Looper.getMainLooper()) return block()
        var result: T? = null
        instrumentation.runOnMainSync { result = block() }
        @Suppress("UNCHECKED_CAST") return result as T
    }
    private fun unlock(expectVault: Boolean = true) {
        clickText("Unlock with screen lock")
        waitForAuthentication("source-export-unlock")
        if (expectVault) findText("Your vault")
    }
    private fun waitForAuthentication(stage: String) {
        try {
            waitUntil(120_000) { auth().state.value.screen == AuthenticationScreen.UNLOCKED }
        } catch (error: Throwable) {
            val state = onMain { auth().state.value }
            VerificationActivity.report(app).edit()
                .putString("cross_failure_stage", stage)
                .putString("cross_failure_screen", state.screen.name)
                .putString("cross_failure_authenticating", state.isAuthenticating.toString())
                .commit()
            throw error
        }
    }
    private fun chooseRoot() {
        waitUntil(20_000) { device.currentPackageName?.contains("documentsui") == true }
        if (!device.hasObject(By.text(VerificationDocumentsProvider.ROOT_TITLE))) {
            click(By.desc(java.util.regex.Pattern.compile("(?i).*(show roots|open navigation drawer|show navigation drawer).*")))
        }
        clickText(VerificationDocumentsProvider.ROOT_TITLE)
    }
    private fun findText(text: String) = find(By.text(text))
    private fun find(selector: BySelector): androidx.test.uiautomator.UiObject2 {
        val deadline = SystemClock.elapsedRealtime() + 20_000
        while (SystemClock.elapsedRealtime() < deadline) {
            try {
                device.findObject(selector)?.let { return it }
                // Scroll only app content, never credential windows or external picker controls.
                if (device.currentPackageName == VerificationActivity.PACKAGE) {
                    device.swipe(device.displayWidth / 2, device.displayHeight * 3 / 4,
                        device.displayWidth / 2, device.displayHeight / 3, 12)
                }
            } catch (_: StaleObjectException) { /* Reacquire refreshed nodes. */ }
            SystemClock.sleep(200)
        }
        error("Public UI control not available")
    }
    private fun clickText(text: String) = click(By.text(text))
    private fun click(selector: BySelector) {
        val deadline = SystemClock.elapsedRealtime() + 20_000
        while (SystemClock.elapsedRealtime() < deadline) {
            try { find(selector).click(); return } catch (_: StaleObjectException) { /* Reacquire. */ }
        }
        error("Public control did not stabilize")
    }
    private fun waitUntil(timeout: Long, predicate: () -> Boolean) {
        val deadline = SystemClock.elapsedRealtime() + timeout
        while (SystemClock.elapsedRealtime() < deadline) {
            if (predicate()) return
            SystemClock.sleep(200)
        }
        error("Manual cross-device stage timed out")
    }
    private fun assertNoLeak() {
        val report = VerificationActivity.report(app)
        assertTrue(report.getInt("captures", 0) > 0)
        assertFalse(report.getBoolean("state_leak", false))
    }
    private fun updateStage(stage: String) {
        VerificationActivity.report(app).edit().putString("cross_role", if (sourceRole) "source" else "target")
            .putString("cross_result", "running").putString("cross_stage", stage)
            .putString("cross_last_stage", stage).commit()
    }
    private fun sha256(bytes: ByteArray) = MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it.toInt() and 0xff) }
    companion object { private const val OWNER = "p11-synthetic-verification-v1" }
}
