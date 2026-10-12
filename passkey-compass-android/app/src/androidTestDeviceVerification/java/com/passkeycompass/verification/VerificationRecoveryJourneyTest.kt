package com.passkeycompass.verification

import android.os.Build
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.os.ParcelFileDescriptor
import android.os.SystemClock
import android.view.KeyEvent
import android.security.keystore.KeyInfo
import androidx.biometric.BiometricManager
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.Lifecycle
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.StaleObjectException
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import com.passkeycompass.application.PasskeyCompassApplication
import com.passkeycompass.core.crypto.RecoveryKeyCodec
import com.passkeycompass.core.security.session.VaultSession
import com.passkeycompass.data.backup.BackupRestoreService
import com.passkeycompass.data.backup.PortableBackupContainer
import com.passkeycompass.data.backup.practice.SamplePracticeBackup
import com.passkeycompass.domain.UnlockMethod
import com.passkeycompass.domain.VaultAccessState
import com.passkeycompass.domain.vault.VaultEntry
import com.passkeycompass.domain.vault.VaultEntryId
import com.passkeycompass.security.RequiresDisposableCredential
import com.passkeycompass.security.ClipboardReceiverActivity
import com.passkeycompass.security.authentication.DeviceVaultRestorer
import com.passkeycompass.security.keystore.DeviceUnlockManager
import com.passkeycompass.ui.authentication.AuthenticationViewModel
import com.passkeycompass.ui.authentication.AuthenticationScreen
import com.passkeycompass.ui.recovery.RecoveryDocumentsViewModel
import com.passkeycompass.ui.recovery.RestoreViewModel
import com.passkeycompass.ui.recovery.RestoreStep
import com.passkeycompass.ui.recovery.RestoreProblem
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestName
import org.junit.runner.RunWith
import java.security.KeyStore
import java.security.MessageDigest
import javax.crypto.SecretKeyFactory
import javax.crypto.SecretKey
import org.json.JSONObject
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

/** Separate testOnly APK/UID; actual production content, sessions, crypto and SAF adapters. */
@RunWith(AndroidJUnit4::class)
class VerificationRecoveryJourneyTest {
    @get:Rule val compose = createAndroidComposeRule<VerificationActivity>()
    @get:Rule val testName = TestName()
    private lateinit var app: PasskeyCompassApplication
    private var bootstrap: DeviceUnlockManager? = null
    private var pin: String? = null
    private var callbackSeconds = 30L
    private var preserveCrossDeviceKit = false
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private val device get() = UiDevice.getInstance(instrumentation)
    private val marker get() = app.noBackupFilesDir.resolve("verification-owner.v1")

    @Before fun prepareOwnedFixture() {
        app = compose.activity.application as PasskeyCompassApplication
        VerificationActivity.requireVerificationPackage(app)
        val arguments = InstrumentationRegistry.getArguments()
        pin = arguments.getString("syntheticCredentialPin")
        if (arguments.getString("manualAuthentication") == "true") {
            require(pin == null)
            callbackSeconds = 120
        } else {
            require(Build.HARDWARE in setOf("ranchu", "goldfish"))
            require(pin != null && pin!!.length in 4..16 && pin!!.all { it in '0'..'9' })
        }
        if (testName.methodName.startsWith("verifyCold")) {
            check(marker.isFile && marker.readText() == OWNER)
            waitForText("Vault locked")
            assertNull(authentication().activeSessionOrNull())
            return
        }
        if (testName.methodName == "restoreCrossDeviceRecoveryKit") {
            require(arguments.getString("manualAuthentication") == "true")
            val manager = DeviceUnlockManager(compose.activity, app.localVaultStorage)
            check(manager.accessState() == VaultAccessState.NotConfigured) { "Cross-device receiver requires an empty verification vault" }
            if (marker.exists()) check(marker.readText() == OWNER) else marker.writeText(OWNER)
            VerificationActivity.resetReport(app)
            waitForText("Private vault. On your phone.")
            return
        }
        val result = AtomicReference<DeviceVaultRestorer.Result>()
        val done = CountDownLatch(1)
        val kit = SamplePracticeBackup().createSample()
        val key = RecoveryKeyCodec.decode(checkNotNull(kit.consumeKeyDisplay()))
        val snapshot = try { BackupRestoreService().openSnapshot(kit.encryptedBackup, key) }
            finally { key.fill(0); kit.close() }
        compose.runOnUiThread {
            val manager = DeviceUnlockManager(compose.activity, app.localVaultStorage).also { bootstrap = it }
            if (!marker.exists()) {
                check(manager.accessState() == VaultAccessState.NotConfigured) { "Refusing an unowned verification vault" }
                marker.writeText(OWNER)
            }
            check(marker.readText() == OWNER)
            VerificationActivity.resetReport(app)
            val target = manager.captureRestoreTarget()
            manager.restore(snapshot, target, UnlockMethod.DEVICE_CREDENTIAL, target.requiresReplacement) {
                result.set(it); done.countDown()
            }
        }
        approvePrompt()
        assertTrue("Fixture restore callback absent", done.await(callbackSeconds, TimeUnit.SECONDS))
        assertEquals(DeviceVaultRestorer.Result.Activated, result.get())
        compose.activityRule.scenario.recreate()
        unlock()
    }

    @After fun cleanup() {
        instrumentation.runOnMainSync { bootstrap?.cancelAuthentication() }
        compose.activityRule.scenario.close()
        if (::app.isInitialized && marker.isFile && marker.readText() == OWNER) {
            val keys = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
            keys.aliases().toList().filter { Regex("passkey_compass_restore_[0-9a-f]{32}_v1").matches(it) }
                .forEach(keys::deleteEntry)
            val retained = if (preserveCrossDeviceKit) setOf(marker, crossReceipt(), VerificationDocumentsProvider.directory(app)) else setOf(marker)
            app.noBackupFilesDir.listFiles().orEmpty().filter { it !in retained }.forEach { check(it.deleteRecursively()) }
            if (preserveCrossDeviceKit) {
                val receipt = JSONObject(crossReceipt().readText())
                check(!keys.containsAlias(receipt.getString("sourceAlias")))
                check(app.localVaultStorage.activeBinding().generationId == null && !app.localVaultStorage.exists())
                receipt.put("sourceKeysRemoved", true)
                crossReceipt().writeText(receipt.toString())
            } else app.deleteSharedPreferences("verification_documents")
            app.sensitiveClipboard.clearIfOwned()
        }
        pin = null
    }

    @Test @RequiresDisposableCredential
    fun createCrossDeviceRecoveryKit() {
        require(InstrumentationRegistry.getArguments().getString("manualAuthentication") == "true")
        val repository = app.createVaultRepository(activeSession())
        val now = System.currentTimeMillis()
        runBlocking {
            repository.save(VaultEntry(VaultEntryId.random(), "Cross-device synthetic account", "cross-device@example.test",
                "fake-cross-device-password", "Synthetic notes for exact second-device comparison", now, now))
        }
        val snapshot = repository.exportSnapshotForBackup()
        val digest = try { sha256(snapshot) } finally { snapshot.fill(0) }
        val source = app.localVaultStorage.activeBinding()
        val sourceCiphertextDigest = sha256(source.snapshotFile.readBytes())
        createKitThroughPicker()
        watchAndAudit(recoveryKeyFromUi())
        notifyManualStep("record-source-key-and-confirm-kit")
        // A person records and confirms the separately held key in the actual UI.
        waitForExternalText("Recovery kit checked", timeout = 240_000)
        waitForExternalText("Latest checked kit covers this vault", timeout = 15_000)
        val file = onlyDocument()
        val backup = file.readBytes()
        try {
            PortableBackupContainer.inspect(backup)
            crossReceipt().writeText(JSONObject().apply {
                put("format", 1); put("fileId", file.name); put("accountCount", 3)
                put("snapshotDigest", digest); put("sourceCiphertextDigest", sourceCiphertextDigest)
                put("backupDigest", sha256(backup)); put("backupBytes", backup.size)
                put("sourceAlias", source.keyAlias); put("sourceKeysRemoved", false)
            }.toString())
        } finally { backup.fill(0) }
        assertNoSavedLeak()
        preserveCrossDeviceKit = true // Cleanup deletes source vault/keys; keeps only ciphertext/public receipt.
    }

    @Test @RequiresDisposableCredential
    fun restoreCrossDeviceRecoveryKit() {
        val incoming = app.noBackupFilesDir.resolve("verification-cross-import")
        val receiptFile = incoming.resolve("receipt.json")
        check(receiptFile.length() in 1..4096)
        val receipt = JSONObject(receiptFile.readText())
        check(receipt.getInt("format") == 1 && receipt.getBoolean("sourceKeysRemoved"))
        val id = receipt.getString("fileId")
        check(Regex("[0-9a-f]{32}\\.pcbak").matches(id))
        check(Regex("[0-9a-f]{64}").matches(receipt.getString("snapshotDigest")))
        val backup = incoming.resolve("backup.pcbak")
        check(backup.length() == receipt.getLong("backupBytes") && backup.length() in 1..PortableBackupContainer.MAX_FILE_BYTES.toLong())
        check(sha256(backup.readBytes()) == receipt.getString("backupDigest"))
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        assertFalse(keyStore.containsAlias(receipt.getString("sourceAlias")))
        val document = VerificationDocumentsProvider.directory(app).resolve(id)
        check(backup.renameTo(document))
        app.getSharedPreferences("verification_documents", 0).edit().putString(id, "Cross-device-backup.pcbak").commit()
        click("Verify an existing backup")
        chooseExistingFile("Cross-device-backup.pcbak")
        waitForText("Enter your separately stored recovery key")
        assertNull(authentication().activeSessionOrNull())
        assertNull(restore().state.value.preview)
        // A valid but unrelated recovery key must not authorize this transferred file.
        val wrong = RecoveryKeyCodec.generate()
        try { field("Recovery key").performTextReplacement(wrong.display) } finally { wrong.close() }
        click("Verify backup")
        compose.waitUntil(15_000) { restore().state.value.problem == RestoreProblem.KEY_OR_FILE_MISMATCH }
        assertNull(restore().state.value.preview)
        assertEquals(VaultAccessState.NotConfigured, DeviceUnlockManager(compose.activity, app.localVaultStorage).accessState())
        click("Enter the key again")
        notifyManualStep("enter-recorded-key-on-receiver-and-verify")
        waitForExternalText("Backup authenticated", timeout = 240_000)
        check(restore().state.value.step == RestoreStep.VERIFIED)
        assertEquals(3, restore().state.value.preview?.accountCount)
        assertTrue(restore().state.value.enteredKey.isEmpty())
        click("Restore accounts on this phone")
        assertFalse(restore().state.value.requiresReplacement)
        click("Phone screen lock")
        notifyManualStep("reenter-key-and-authorize-new-phone-restore")
        waitForExternalText("Vault restored", timeout = 240_000)
        val binding = app.localVaultStorage.activeBinding()
        assertNotEquals(receipt.getString("sourceAlias"), binding.keyAlias)
        assertTrue(keyStore.containsAlias(binding.keyAlias))
        assertFalse(keyStore.containsAlias(receipt.getString("sourceAlias")))
        assertNull(authentication().activeSessionOrNull())
        assertTrue(restore().state.value.enteredKey.isEmpty())
        assertNotEquals(receipt.getString("sourceCiphertextDigest"), sha256(binding.snapshotFile.readBytes()))
        click("Go to unlock")
        unlock()
        val repository = app.createVaultRepository(activeSession())
        val snapshot = repository.exportSnapshotForBackup()
        try { assertEquals("Every restored field/ID/timestamp must match the source", receipt.getString("snapshotDigest"), sha256(snapshot)) }
        finally { snapshot.fill(0) }
        assertEquals(3, runBlocking { repository.listSummaries("").size })
        clickTab("Recovery")
        waitForText("No checked kit recorded for this vault")
        compose.runOnUiThread { compose.activity.captureSavedBundle() }
        assertNoSavedLeak()
        VerificationActivity.report(app).edit().putBoolean("cross_device_passed", true).commit()
    }

    @Test @RequiresDisposableCredential
    fun strongBiometricUnlockAndCredentialFallbackPreserveTheVaultKey() {
        require(pin == null && InstrumentationRegistry.getArguments().getString("manualAuthentication") == "true")
        assertEquals("Enrolled strong biometric required for this opted-in case", BiometricManager.BIOMETRIC_SUCCESS,
            BiometricManager.from(app).canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG))
        val binding = app.localVaultStorage.activeBinding()
        val before = binding.snapshotFile.readBytes()
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val key = store.getKey(binding.keyAlias, null) as SecretKey
        assertNull(key.encoded)
        val info = SecretKeyFactory.getInstance("AES", "AndroidKeyStore").getKeySpec(key, KeyInfo::class.java) as KeyInfo
        assertTrue(info.isUserAuthenticationRequired)
        assertEquals(0, info.userAuthenticationValidityDurationSeconds)
        clickTab("Settings")
        click("Change preferred unlock")
        click("Fingerprint or face")
        notifyManualStep("approve-strong-biometric-preference-change")
        click("Use fingerprint or face")
        waitForAuthenticationScreen(AuthenticationScreen.UNLOCKED, timeout = 120_000)
        assertEquals(UnlockMethod.BIOMETRIC, app.localVaultStorage.preferredUnlockMethod())
        click("Lock vault")
        waitForText("Vault locked")
        notifyManualStep("approve-strong-biometric-unlock")
        click("Unlock with fingerprint or face")
        waitForText("Your vault", timeout = 120_000)
        assertEquals(binding, app.localVaultStorage.activeBinding())
        assertArrayEquals(before, binding.snapshotFile.readBytes())
        compose.runOnUiThread { authentication().lock() }
        waitForText("Vault locked")
        notifyManualStep("approve-one-off-phone-credential-fallback")
        click("Use phone screen lock instead")
        waitForText("Your vault", timeout = 120_000)
        assertEquals(UnlockMethod.BIOMETRIC, app.localVaultStorage.preferredUnlockMethod())
        assertEquals(binding, app.localVaultStorage.activeBinding())
        assertArrayEquals(before, binding.snapshotFile.readBytes())
        assertEquals(2, runBlocking { app.createVaultRepository(activeSession()).listSummaries("").size })
        instrumentation.sendStatus(5, Bundle().apply { putBoolean("key_inside_secure_hardware", info.isInsideSecureHardware) })
    }

    @Test @RequiresDisposableCredential
    fun missingDeviceKeyFailsClosedWithoutReplacingTheVault() {
        val binding = app.localVaultStorage.activeBinding()
        val before = binding.snapshotFile.readBytes()
        val session = activeSession()
        compose.runOnUiThread { authentication().lock() }
        assertTrue(session.isClosed)
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        assertTrue(Regex("passkey_compass_restore_[0-9a-f]{32}_v1").matches(binding.keyAlias))
        store.deleteEntry(binding.keyAlias) // Only this synthetic generation; not enrollment/lock invalidation.
        compose.activityRule.scenario.recreate()
        waitForText("This phone needs recovery.")
        assertNull(authentication().activeSessionOrNull())
        assertNull(authentication().state.value.navigationSession)
        assertFalse(store.containsAlias(binding.keyAlias))
        assertEquals(binding, app.localVaultStorage.activeBinding())
        assertArrayEquals(before, binding.snapshotFile.readBytes())
        assertEquals(VaultAccessState.RecoveryRequired, DeviceUnlockManager(compose.activity, app.localVaultStorage).accessState())
    }

    private fun waitForExternalText(text: String, timeout: Long) {
        check(device.wait(Until.hasObject(By.text(text)), timeout)) { "Manual UI action did not reach '$text'" }
    }

    private fun waitForAuthenticationScreen(screen: AuthenticationScreen, timeout: Long) {
        val deadline = SystemClock.elapsedRealtime() + timeout
        while (SystemClock.elapsedRealtime() < deadline) {
            if (authentication().state.value.screen == screen) return
            SystemClock.sleep(100)
        }
        error("Authentication did not reach $screen")
    }

    private fun crossReceipt() = app.noBackupFilesDir.resolve("verification-cross-receipt.json")
    private fun sha256(bytes: ByteArray): String = MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it.toInt() and 0xff) }
    private fun notifyManualStep(stage: String) = instrumentation.sendStatus(5, Bundle().apply { putString("cross_stage", stage) })

    @Test @RequiresDisposableCredential
    fun realRecoveryScreenCopyPastesIntoAnotherAppAndLocksTheVault() {
        createKitThroughPicker()
        var displayedKey: String? = recoveryKeyFromUi()
        val receiverPackage = instrumentation.context.packageName
        val receiverUid = app.packageManager.getApplicationInfo(receiverPackage, 0).uid
        assertNotEquals("Clipboard receiver must have a separate UID", app.applicationInfo.uid, receiverUid)
        try {
            watchAndAudit(checkNotNull(displayedKey))
            val encrypted = onlyDocument().readBytes()
            val key = RecoveryKeyCodec.decode(checkNotNull(displayedKey))
            try { assertEquals(2, BackupRestoreService().preview(encrypted, key).accountCount) }
            finally { encrypted.fill(0); key.fill(0) }
            val session = activeSession()
            click("Copy recovery key")
            waitForText("Copy recovery key again")
            val activity = compose.activity
            compose.runOnUiThread {
                activity.startActivity(Intent().apply {
                    component = ComponentName(receiverPackage, ClipboardReceiverActivity::class.java.name)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                })
            }
            waitForExternalText("Receiver UID: $receiverUid", 20_000)
            val stopDeadline = SystemClock.elapsedRealtime() + 10_000
            while (compose.activityRule.scenario.state != Lifecycle.State.CREATED && SystemClock.elapsedRealtime() < stopDeadline) SystemClock.sleep(100)
            assertEquals(Lifecycle.State.CREATED, compose.activityRule.scenario.state)
            assertTrue("Leaving the real recovery screen must revoke its vault session", session.isClosed)
            clickSystem(By.text("Paste synthetic clipboard"))
            val pasteDeadline = SystemClock.elapsedRealtime() + 10_000
            var matched = false
            while (!matched && SystemClock.elapsedRealtime() < pasteDeadline) {
                matched = device.findObject(By.desc("Synthetic clipboard receiver"))?.text == displayedKey
                if (!matched) SystemClock.sleep(100)
            }
            // Never include the generated key in an assertion message or selector.
            assertTrue("The Recovery Copy action must paste its generated key into the external field", matched)
            clickSystem(By.text("Return to source"))
            waitForText("Vault locked")
            assertNull(authentication().activeSessionOrNull())
            compose.runOnUiThread { activity.captureSavedBundle(); app.sensitiveClipboard.clearIfOwned() }
            assertNoSavedLeak()
        } finally {
            displayedKey = null
            if (device.currentPackageName == receiverPackage) device.pressBack()
        }
    }

    @Test @RequiresDisposableCredential
    fun realSafExportVerifyAndRestore() {
        val selectedBefore = app.localVaultStorage.activeBinding().generationId
        val previous = activeSession()
        createKitThroughPicker()
        assertTrue(previous.isClosed)
        var recordedKey: String? = recoveryKeyFromUi()
        try {
            watchAndAudit(checkNotNull(recordedKey))
            click("I've stored my recovery key")
            field("Recovery key").performTextReplacement(checkNotNull(recordedKey))
            watchAndAudit(checkNotNull(recordedKey))
            click("Confirm recovery key")
            waitForText("Recovery kit checked")
            waitForText("Latest checked kit covers this vault")
            val file = onlyDocument()
            val encrypted = file.readBytes()
            val secret = RecoveryKeyCodec.decode(checkNotNull(recordedKey))
            try { assertEquals(2, BackupRestoreService().preview(encrypted, secret).accountCount) }
            finally { encrypted.fill(0); secret.fill(0) }
            val counters = app.getSharedPreferences("verification_documents", 0)
            assertTrue("SAF descriptor write must execute", counters.getInt("writes", 0) > 0)
            assertTrue("SAF readback must execute", counters.getInt("reads", 0) > 0)

            val beforeImport = activeSession()
            click("Verify a saved backup")
            chooseExistingFile(documentTitle(file.name))
            assertTrue(beforeImport.isClosed)
            waitForText("Enter your separately stored recovery key")
            field("Recovery key").performTextReplacement("NOT-A-RECOVERY-KEY")
            click("Verify backup")
            waitForText("Check your recorded key:", substring = true)
            assertNull(restore().state.value.preview)
            click("Enter the key again")
            field("Recovery key").performTextReplacement(checkNotNull(recordedKey))
            watchAndAudit(checkNotNull(recordedKey))
            click("Verify backup")
            waitForText("Backup authenticated")
            assertEquals(2, restore().state.value.preview?.accountCount)
            assertTrue(restore().state.value.enteredKey.isEmpty())
            click("Restore accounts on this phone")
            click("Phone screen lock")
            click("I understand and want to replace the active vault")
            field("Enter the recovery key again").performTextReplacement(checkNotNull(recordedKey))
            watchAndAudit(checkNotNull(recordedKey))
            click("Authorize replacement and restore")
            approvePrompt()
            waitForText("Vault restored", timeout = callbackSeconds * 1_000)
            assertNotEquals(selectedBefore, app.localVaultStorage.activeBinding().generationId)
            assertTrue(restore().state.value.enteredKey.isEmpty())
            click("Go to unlock")
            waitForText("Vault locked")
            unlock()
            assertEquals(2, runBlocking { app.createVaultRepository(activeSession()).listSummaries("").size })
            clickTab("Recovery")
            waitForText("No checked kit recorded for this vault")
            assertNoSavedLeak()
        } finally { recordedKey = null }
    }

    @Test @RequiresDisposableCredential
    fun realSafCancellationRevokesSessionWithoutCreatingAKit() {
        val previous = activeSession()
        clickTab("Recovery")
        click("Make a new recovery kit")
        click("Open Android picker")
        chooseRoot()
        // Judge the actual cancellation result; UiDevice's injection boolean is OEM-dependent.
        device.pressBack()
        val deadline = SystemClock.elapsedRealtime() + 2_000
        while (SystemClock.elapsedRealtime() < deadline && device.currentPackageName?.contains("documentsui") == true) SystemClock.sleep(100)
        if (device.currentPackageName?.contains("documentsui") == true) {
            ParcelFileDescriptor.AutoCloseInputStream(instrumentation.uiAutomation.executeShellCommand("input keyevent 4")).use { it.readBytes() }
        }
        waitForText("Vault locked")
        assertTrue(previous.isClosed)
        assertNull(documents().state.value.exportDestination)
        assertTrue(VerificationDocumentsProvider.directory(app).listFiles().orEmpty().isEmpty())
        unlock()
        clickTab("Recovery")
        waitForText("No checked kit recorded for this vault")
    }

    @Test @RequiresDisposableCredential
    fun prepareEditorProcessDeath() {
        click("Add account")
        field("Site or account name").performTextReplacement(VerificationActivity.TITLE)
        field("Username or email").performTextReplacement(VerificationActivity.USERNAME)
        field("Password").performTextReplacement(VerificationActivity.PASSWORD)
        field("Notes (optional)").performTextReplacement(VerificationActivity.NOTES)
        compose.runOnUiThread {
            compose.activity.watchVaultKey(activeSessionOnMain())
            compose.activity.captureSavedBundle()
        }
        assertNoSavedLeak()
        awaitExternalDeath("editor-ready")
    }

    @Test @RequiresDisposableCredential
    fun prepareRestoreEntryProcessDeath() {
        val kit = SamplePracticeBackup().createSample()
        var sampleKey: String? = kit.consumeKeyDisplay()
        try {
            val directory = VerificationDocumentsProvider.directory(app)
            val id = java.util.UUID.randomUUID().toString().replace("-", "") + ".pcbak"
            directory.resolve(id).writeBytes(kit.encryptedBackup)
            app.getSharedPreferences("verification_documents", 0).edit().putString(id, "Process-preview.pcbak").commit()
            clickTab("Recovery")
            click("Verify a backup")
            chooseExistingFile("Process-preview.pcbak")
            try {
                waitForText("Enter your separately stored recovery key")
            } catch (failure: androidx.compose.ui.test.ComposeTimeoutException) {
                val state = restore().state.value
                throw AssertionError(
                    "Restore-entry prerequisite failed (step=${state.step}, problem=${state.problem}, " +
                        "selected=${state.hasSelectedFile}, pickerOpen=${documents().state.value.restoreOpen}, " +
                        "lifecycle=${compose.activity.lifecycle.currentState}, foreground=${device.currentPackageName})",
                    failure,
                )
            }
            field("Recovery key").performTextReplacement(checkNotNull(sampleKey))
            watchAndAudit(checkNotNull(sampleKey))
            assertTrue("Entered synthetic restore key must be present before death", restore().state.value.enteredKey.isNotEmpty())
            awaitExternalDeath("restore-ready")
        } finally { sampleKey = null; kit.close() }
    }

    @Test @RequiresDisposableCredential
    fun verifyColdRestartNeedsAuthenticationAndDiscardsDraft() {
        assertNull(authentication().activeSessionOrNull())
        assertNull(authentication().state.value.navigationSession)
        assertTrue(restore().state.value.enteredKey.isEmpty())
        assertNull(restore().state.value.preview)
        assertFalse(documents().state.value.restoreOpen)
        assertNoSavedLeak()
        unlock()
        assertEquals(2, runBlocking { app.createVaultRepository(activeSession()).listSummaries("").size })
        click("Add account")
        for (label in listOf("Site or account name", "Username or email", "Password", "Notes (optional)")) {
            field(label).assert(SemanticsMatcher.expectValue(SemanticsProperties.EditableText, androidx.compose.ui.text.AnnotatedString("")))
        }
    }

    private fun createKitThroughPicker() {
        clickTab("Recovery")
        click("Make a new recovery kit")
        click("Open Android picker")
        chooseRoot()
        clickSystem(By.text(java.util.regex.Pattern.compile("(?i)save")))
        waitForText("Vault locked")
        val destination = checkNotNull(documents().state.value.exportDestination)
        assertEquals("${VerificationActivity.PACKAGE}.documents", android.net.Uri.parse(destination).authority)
        assertNull(authentication().activeSessionOrNull())
        unlock(expectVault = false)
        waitForText("Store your recovery key separately")
    }

    private fun chooseRoot() {
        // Launchers are in Compose effects; drive them before waiting on the external picker.
        compose.mainClock.advanceTimeBy(100)
        val deadline = SystemClock.elapsedRealtime() + 20_000
        while (SystemClock.elapsedRealtime() < deadline && device.currentPackageName == VerificationActivity.PACKAGE) {
            compose.mainClock.advanceTimeByFrame()
            SystemClock.sleep(100)
        }
        check(device.currentPackageName?.contains("documentsui") == true) { "Expected Android's document picker" }
        if (!device.hasObject(By.text(VerificationDocumentsProvider.ROOT_TITLE))) {
            clickSystem(By.desc(java.util.regex.Pattern.compile("(?i).*(show roots|open navigation drawer|show navigation drawer).*")))
        }
        clickSystem(By.text(VerificationDocumentsProvider.ROOT_TITLE))
        device.waitForIdle()
    }

    private fun chooseExistingFile(title: String) {
        chooseRoot()
        clickSystem(By.text(title))
    }

    private fun clickSystem(selector: BySelector) {
        val deadline = SystemClock.elapsedRealtime() + 15_000
        while (SystemClock.elapsedRealtime() < deadline) {
            try {
                val node = device.findObject(selector)
                if (node != null) {
                    val bounds = node.visibleBounds
                    // Picker rows/buttons move while drawer/IME/layout animations settle.
                    // Re-resolve and require stable visible bounds before touch injection.
                    SystemClock.sleep(250)
                    val current = device.findObject(selector)
                    if (!bounds.isEmpty && current?.visibleBounds == bounds) { current.click(); return }
                }
            } catch (_: StaleObjectException) {
                // DocumentsUI refreshes its roots/rows; reacquire the object rather than reuse it.
            }
            SystemClock.sleep(100)
        }
        error("Owned system-picker control did not become stable")
    }

    private fun recoveryKeyFromUi(): String {
        var value: String? = null
        compose.waitUntil(15_000) {
            val nodes = compose.onAllNodes(SemanticsMatcher("Grouped synthetic recovery display") { node ->
                node.config.getOrNull(SemanticsProperties.Text)?.any { VerificationActivity.KEY_FORMAT.matches(it.text) } == true
            }).fetchSemanticsNodes()
            value = nodes.firstOrNull()?.config?.getOrNull(SemanticsProperties.Text)?.firstOrNull()?.text
            value != null
        }
        return checkNotNull(value)
    }

    private fun watchAndAudit(text: String) {
        compose.runOnUiThread { compose.activity.watchText(text); compose.activity.captureSavedBundle() }
        assertNoSavedLeak()
    }

    private fun assertNoSavedLeak() {
        val report = VerificationActivity.report(app)
        assertTrue("Real Activity bundle must be audited", report.getInt("captures", 0) > 0)
        assertFalse("Sensitive data must not enter saved state", report.getBoolean("state_leak", false))
    }

    private fun awaitExternalDeath(stage: String) {
        compose.runOnUiThread { VerificationActivity.report(app).edit().putString("stage", stage).commit() }
        instrumentation.sendStatus(5, Bundle().apply { putString("probe_stage", stage) })
        // The controller kills this process; reaching the timeout is a failure, never a JUnit pass.
        compose.waitUntil(180_000) { false }
    }

    private fun onlyDocument() = VerificationDocumentsProvider.directory(app).listFiles().orEmpty().single { it.extension == "pcbak" }
    private fun documentTitle(id: String) = checkNotNull(app.getSharedPreferences("verification_documents", 0).getString(id, null))
    private fun authentication() = ViewModelProvider(compose.activity)[AuthenticationViewModel::class.java]
    private fun restore() = ViewModelProvider(compose.activity)[RestoreViewModel::class.java]
    private fun documents() = ViewModelProvider(compose.activity)[RecoveryDocumentsViewModel::class.java]
    private fun activeSessionOnMain() = checkNotNull(authentication().activeSessionOrNull())
    private fun activeSession(): VaultSession {
        var session: VaultSession? = null
        compose.runOnUiThread { session = activeSessionOnMain() }
        return checkNotNull(session)
    }

    private fun unlock(expectVault: Boolean = true) {
        waitForText("Vault locked")
        click("Unlock with screen lock")
        approvePrompt()
        compose.waitUntil(callbackSeconds * 1_000) { authentication().state.value.screen == AuthenticationScreen.UNLOCKED }
        if (expectVault) waitForText("Your vault")
    }

    private fun click(text: String) = compose.onNodeWithText(text).performScrollTo().performClick()
    private fun clickTab(text: String) = compose.onNode(hasText(text) and hasClickAction()).performClick()
    private fun field(label: String) = compose.onNode(hasText(label) and hasSetTextAction()).performScrollTo()
    private fun waitForText(text: String, substring: Boolean = false, timeout: Long = 15_000) {
        // Returning from DocumentsUI can briefly leave no resumed Compose root.
        // Poll for the root and requested state within the same bounded deadline.
        compose.waitUntil(timeout) {
            compose.onAllNodesWithText(text, substring = substring)
                .fetchSemanticsNodes(atLeastOneRootRequired = false).isNotEmpty()
        }
    }

    private fun approvePrompt() {
        val synthetic = pin ?: run { notifyManualStep("approve-android-authentication-on-device"); return }
        val deadline = SystemClock.elapsedRealtime() + 20_000
        var focused = false
        while (!focused && SystemClock.elapsedRealtime() < deadline) {
            focused = ParcelFileDescriptor.AutoCloseInputStream(instrumentation.uiAutomation.executeShellCommand("dumpsys window displays")).bufferedReader().use { reader ->
                reader.lineSequence().any { "mCurrentFocus=" in it && "BiometricPrompt" in it }
            }
            if (!focused) SystemClock.sleep(100)
        }
        assertTrue("System prompt not focused", focused)
        device.waitForIdle()
        if (Build.VERSION.SDK_INT >= 37) {
            // API37 uses a Compose PIN pad, not a focused EditText. Wait for its
            // actual controls and tap public digit buttons rather than sending
            // key events while the new prompt is still acquiring input focus.
            assertTrue("Synthetic credential keypad unavailable",
                device.wait(Until.hasObject(By.pkg("com.android.systemui").res("cred_pin_pad")), 10_000))
            synthetic.forEach { digit ->
                checkNotNull(device.wait(Until.findObject(By.pkg("com.android.systemui").text(digit.toString())), 5_000))
                    .click()
            }
            checkNotNull(device.wait(Until.findObject(By.res("com.android.systemui", "key_enter")), 5_000)).click()
        } else {
            SystemClock.sleep(500)
            synthetic.forEach { check(device.pressKeyCode(KeyEvent.KEYCODE_0 + it.digitToInt())) }
            check(device.pressKeyCode(KeyEvent.KEYCODE_ENTER))
        }
    }

    companion object { private const val OWNER = "p11-synthetic-verification-v1" }
}
