package com.passkeycompass.ui.vault

import android.content.ClipboardManager
import android.content.res.Configuration
import android.os.Bundle
import android.os.Build
import android.os.ParcelFileDescriptor
import android.os.SystemClock
import android.view.KeyEvent
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.unit.dp
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiDevice
import com.passkeycompass.MainActivity
import com.passkeycompass.core.crypto.RecoveryKeyCodec
import com.passkeycompass.core.security.session.VaultSession
import com.passkeycompass.data.backup.BackupRestoreService
import com.passkeycompass.data.backup.practice.SamplePracticeBackup
import com.passkeycompass.domain.AutoLockTimeout
import com.passkeycompass.domain.UnlockMethod
import com.passkeycompass.security.RequiresDisposableCredential
import com.passkeycompass.security.authentication.DeviceVaultRestorer
import com.passkeycompass.security.keystore.DeviceUnlockManager
import com.passkeycompass.ui.authentication.AuthenticationScreen
import com.passkeycompass.ui.authentication.AuthenticationViewModel
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

/** Actual app/Compose graph with real credential prompts and isolated encrypted fixture storage. */
@RunWith(AndroidJUnit4::class)
class VaultUiJourneyTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()
    private lateinit var app: VaultUiTestApplication
    private var bootstrapManager: DeviceUnlockManager? = null
    private var pin: String? = null
    private var callbackSeconds = 30L

    @Before fun bootstrapSyntheticGeneration() {
        app = compose.activity.application as? VaultUiTestApplication
            ?: error("Select VaultUiJourneyRunner for isolated UI tests")
        val arguments = InstrumentationRegistry.getArguments()
        pin = arguments.getString("syntheticCredentialPin")
        if (arguments.getString("manualAuthentication") == "true") {
            require(pin == null) { "Manual mode must not receive a credential argument" }
            callbackSeconds = 120
        } else {
            require(Build.HARDWARE in setOf("ranchu", "goldfish")) { "Automatic system input is emulator-only" }
            require(pin != null && pin!!.length in 4..16 && pin!!.all { it in '0'..'9' }) { "Use manual approval or a disposable emulator PIN" }
        }
        val kit = SamplePracticeBackup().createSample()
        val secret = RecoveryKeyCodec.decode(checkNotNull(kit.consumeKeyDisplay()))
        val snapshot = try { BackupRestoreService().openSnapshot(kit.encryptedBackup, secret) }
            finally { secret.fill(0); kit.close() }
        val result = AtomicReference<DeviceVaultRestorer.Result>()
        val done = CountDownLatch(1)
        compose.runOnUiThread {
            val manager = DeviceUnlockManager(compose.activity, app.localVaultStorage).also { bootstrapManager = it }
            val target = manager.captureRestoreTarget()
            manager.restore(snapshot, target, UnlockMethod.DEVICE_CREDENTIAL, target.requiresReplacement) { result.set(it); done.countDown() }
        }
        approveSystemPrompt()
        assertTrue("Synthetic restore callback absent", done.await(callbackSeconds, TimeUnit.SECONDS))
        assertEquals("Synthetic generation activation failed", DeviceVaultRestorer.Result.Activated, result.get())
        assertTrue(snapshot.all { it == 0.toByte() })
        app.recordFixtureGeneration()
        compose.activityRule.scenario.recreate()
        waitForText("Vault locked")
        unlockThroughUi()
    }

    @After fun cleanup() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync { bootstrapManager?.cancelAuthentication() }
        compose.activityRule.scenario.close()
        if (::app.isInitialized) app.disposeFixture()
        pin = null
    }

    @Test @RequiresDisposableCredential
    fun physicalLargeTextNavigationDialogsAndKeyboardKeepActionsReachable() {
        val configuration = Configuration(compose.activity.resources.configuration)
        val arguments = InstrumentationRegistry.getArguments()
        arguments.getString("expectedFontScale")?.let { assertEquals(it.toFloat(), configuration.fontScale, 0.01f) }
        arguments.getString("expectedOrientation")?.let {
            assertEquals(if (it == "landscape") Configuration.ORIENTATION_LANDSCAPE else Configuration.ORIENTATION_PORTRAIT, configuration.orientation)
        }
        arguments.getString("expectedWidthDp")?.let { assertEquals(it.toInt(), configuration.screenWidthDp) }
        arguments.getString("expectedHeightDp")?.let { assertEquals(it.toInt(), configuration.screenHeightDp) }
        for (label in listOf("Vault", "Recovery", "Passkeys", "Settings")) {
            compose.onNode(hasText(label) and hasClickAction())
                .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab))
                .assertIsDisplayed().assertHeightIsAtLeast(48.dp)
        }
        clickTab("Settings")
        compose.onNodeWithText("Erase local vault").performScrollTo().performClick()
        compose.onNodeWithText("Continue").assertIsNotEnabled()
        val acknowledgement = compose.onNodeWithText("I understand this cannot be undone")
        if (!acknowledgement.isDisplayed()) acknowledgement.performScrollTo()
        acknowledgement.assertIsDisplayed().assertHeightIsAtLeast(48.dp).performClick().assertIsOn()
        compose.onNodeWithText("Continue").assertIsEnabled()
        compose.onNodeWithText("Cancel").assertIsDisplayed().performClick()
        assertEquals(2, runBlocking { app.createVaultRepository(activeSession()).listSummaries("").size })
        clickTab("Recovery")
        compose.onNodeWithText("Make a new recovery kit").performScrollTo().performClick()
        compose.onNodeWithText("Open Android picker").performScrollTo().assertIsDisplayed().assertHeightIsAtLeast(48.dp)
        compose.onNodeWithText("Not now").performScrollTo().assertIsDisplayed().performClick()
        clickTab("Vault")
        waitForText("Your vault")
        compose.waitForIdle()
        addDraft()
        compose.runOnUiThread {
            WindowCompat.getInsetsController(compose.activity.window, compose.activity.window.decorView).hide(WindowInsetsCompat.Type.ime())
        }
        compose.waitForIdle()
        compose.onNodeWithText("Generate secure password").performScrollTo().performClick()
        waitForText("Password generator")
        compose.waitUntil(10_000) { compose.onAllNodesWithText("Symbols").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("Symbols").performScrollTo().assertIsDisplayed().assertHeightIsAtLeast(48.dp)
        compose.onNodeWithText("Use password").assertIsDisplayed().performClick()
        field("Notes (optional)").performClick()
        compose.runOnUiThread {
            WindowCompat.getInsetsController(compose.activity.window, compose.activity.window.decorView).show(WindowInsetsCompat.Type.ime())
        }
        waitForStableIme()
        val save = compose.onNodeWithText("Save account").performScrollTo().assertIsDisplayed().assertHeightIsAtLeast(48.dp)
        compose.waitForIdle()
        val bounds = save.fetchSemanticsNode().boundsInWindow
        var keyboardTop = 0
        compose.runOnUiThread {
            val activity = compose.activity
            val insets = checkNotNull(ViewCompat.getRootWindowInsets(activity.window.decorView))
            assertTrue("Use the real visible keyboard, not a hidden-IME substitute", insets.isVisible(WindowInsetsCompat.Type.ime()))
            keyboardTop = activity.windowManager.currentWindowMetrics.bounds.height() - insets.getInsets(WindowInsetsCompat.Type.ime()).bottom
        }
        assertTrue("Save action must remain above the physical IME (bottom=${bounds.bottom}, keyboardTop=$keyboardTop, height=${bounds.height})", bounds.bottom <= keyboardTop + 1 && bounds.height > 0)
        save.performClick()
        waitForText("Your vault")
        assertEquals(3, runBlocking { app.createVaultRepository(activeSession()).listSummaries("").size })
        InstrumentationRegistry.getInstrumentation().sendStatus(5, Bundle().apply {
            putFloat("layout_font_scale", configuration.fontScale)
            putInt("layout_orientation", configuration.orientation)
            putInt("layout_width_dp", configuration.screenWidthDp)
            putInt("layout_height_dp", configuration.screenHeightDp)
            putBoolean("ime_save_above_keyboard", true)
            putBoolean("erase_cancel_preserved_vault", true)
        })
    }

    private fun waitForStableIme() {
        // Platform keyboard animations use the real clock, not Compose's test clock.
        // Visibility can become true before the final viewport/insets have arrived.
        var lastBottom = -1
        var stableSince = SystemClock.elapsedRealtime()
        compose.waitUntil(10_000) {
            var bottom = -1
            compose.runOnUiThread {
                val insets = ViewCompat.getRootWindowInsets(compose.activity.window.decorView)
                if (insets?.isVisible(WindowInsetsCompat.Type.ime()) == true) {
                    bottom = insets.getInsets(WindowInsetsCompat.Type.ime()).bottom
                }
            }
            if (bottom != lastBottom) {
                lastBottom = bottom
                stableSince = SystemClock.elapsedRealtime()
            }
            bottom > 0 && SystemClock.elapsedRealtime() - stableSince >= 500
        }
        compose.waitForIdle()
    }

    @Test @RequiresDisposableCredential
    fun vaultCrudSearchGeneratorRevealCopyAndManualLock() {
        addDraft()
        compose.onNodeWithText("Generate secure password").performScrollTo().performClick()
        compose.onNodeWithText("Uppercase letters").performScrollTo().performClick()
        compose.onNodeWithText("Numbers").performScrollTo().performClick()
        compose.onNodeWithText("Symbols").performScrollTo().performClick()
        compose.onNodeWithText("Use password").performClick()
        compose.onNodeWithText("Save account").performScrollTo().performClick()
        waitForText("Your vault")
        waitForText("3 saved accounts")
        compose.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(VaultUiCanaries.TITLE))
        waitForText(VaultUiCanaries.TITLE)
        val repository = app.createVaultRepository(activeSession())
        val summary = runBlocking { repository.listSummaries(VaultUiCanaries.TITLE).single() }
        val saved = checkNotNull(runBlocking { repository.get(summary.id) })
        assertTrue("Generator options must reach the saved account", saved.password.length == 20 && saved.password.all { it in 'a'..'z' })
        assertEquals(VaultUiCanaries.NOTES, saved.notes)

        searchThroughUi("no-synthetic-match")
        assertTrue("No-match query must exclude stored accounts", runBlocking { repository.listSummaries("no-synthetic-match").isEmpty() })
        compose.onNode(hasScrollToIndexAction()).performScrollToIndex(0)
        waitForText("0 matching accounts")
        compose.onNode(hasScrollToIndexAction()).performScrollToNode(hasText("No matching accounts"))
        waitForText("No matching accounts")
        searchThroughUi(VaultUiCanaries.USERNAME)
        assertEquals(summary.id, runBlocking { repository.listSummaries(VaultUiCanaries.USERNAME).single().id })
        compose.onNode(hasScrollToIndexAction()).performScrollToIndex(0)
        waitForText("1 matching account")
        compose.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(VaultUiCanaries.TITLE))
        waitForText(VaultUiCanaries.TITLE)
        compose.onNodeWithText(VaultUiCanaries.TITLE).performScrollTo().performClick()
        waitForText("Copy password")
        compose.onNode(hasText("Password") and SemanticsMatcher.keyIsDefined(SemanticsProperties.EditableText))
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Password))
        compose.onNodeWithContentDescription("Show password").performClick()
        compose.onNodeWithContentDescription("Hide password").assertExists()
        compose.onNodeWithText("Copy password").performScrollTo().performClick()
        var copied: String? = null
        compose.waitUntil(10_000) {
            compose.runOnUiThread {
                if (compose.activity.hasWindowFocus()) {
                    val clipboard = compose.activity.getSystemService(ClipboardManager::class.java)
                    copied = clipboard.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.text?.toString()
                }
            }
            copied == saved.password
        }
        copied = null
        compose.onNodeWithText("Edit account").performScrollTo().performClick()
        field("Site or account name").performTextReplacement(VaultUiCanaries.EDITED_TITLE)
        field("Password").performTextReplacement(VaultUiCanaries.PASSWORD)
        compose.onNodeWithText("Save account").performScrollTo().performClick()
        waitForText("Your vault")
        compose.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(VaultUiCanaries.EDITED_TITLE))
        waitForText(VaultUiCanaries.EDITED_TITLE)
        compose.onNodeWithText(VaultUiCanaries.EDITED_TITLE).performScrollTo().performClick()
        waitForText("Delete account")
        compose.onNodeWithText("Delete account").performScrollTo().performClick()
        compose.onNodeWithText("Cancel").performClick()
        assertNotNull(runBlocking { repository.get(summary.id) })
        compose.onNodeWithText("Back").performScrollTo().performClick()
        val session = activeSession()
        compose.onNodeWithText("Lock vault").performScrollTo().performClick()
        waitForText("Vault locked")
        assertTrue(session.isClosed)
        assertFalse(compose.activity.getSystemService(ClipboardManager::class.java).primaryClipDescription?.label?.toString()?.startsWith("passkey-compass-") == true)
        assertTrue(runCatching { runBlocking { repository.get(summary.id) } }.isFailure)

        unlockThroughUi()
        waitForText(VaultUiCanaries.EDITED_TITLE)
        compose.onNodeWithText(VaultUiCanaries.EDITED_TITLE).performScrollTo().performClick()
        waitForText("Delete account")
        compose.onNodeWithContentDescription("Show password").assertExists()
        compose.onNodeWithText("Delete account").performScrollTo().performClick()
        compose.onNodeWithText("Delete", substring = false).performClick()
        waitForText("Your vault")
        val reopened = app.createVaultRepository(activeSession())
        assertNull(runBlocking { reopened.get(summary.id) })
        assertEquals(2, runBlocking { reopened.listSummaries("").size })
    }

    @Test @RequiresDisposableCredential
    fun backgroundAndRecreationDiscardDraftAndExcludeCanariesFromSavedBundle() {
        addDraft()
        auditCurrentSensitiveBundle()
        val beforeStop = activeSession()
        compose.activityRule.scenario.moveToState(Lifecycle.State.CREATED)
        assertTrue(beforeStop.isClosed)
        compose.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
        waitForText("Vault locked")
        unlockThroughUi()
        assertBlankNewEditor()
        field("Site or account name").performTextReplacement(VaultUiCanaries.TITLE)
        field("Username or email").performTextReplacement(VaultUiCanaries.USERNAME)
        field("Password").performTextReplacement(VaultUiCanaries.PASSWORD)
        field("Notes (optional)").performTextReplacement(VaultUiCanaries.NOTES)
        val beforeRecreation = activeSession()
        val capturesBefore = app.savedStateAudit.captures
        compose.activityRule.scenario.recreate()
        waitForText("Vault locked")
        assertTrue(beforeRecreation.isClosed)
        assertTrue(app.savedStateAudit.captures > capturesBefore)
        assertFalse("Sensitive canaries must not enter the real Activity bundle", app.savedStateAudit.foundCanary)
        unlockThroughUi()
        assertBlankNewEditor()
        assertEquals(2, runBlocking { app.createVaultRepository(activeSession()).listSummaries("").size })
    }

    @Test @RequiresDisposableCredential
    fun navigationDisposesTheUnsavedEditor() {
        addDraft()
        dismissKeyboard()
        field("Site or account name").assert(SemanticsMatcher.expectValue(
            SemanticsProperties.EditableText, androidx.compose.ui.text.AnnotatedString(VaultUiCanaries.TITLE),
        ))
        clickTab("Passkeys")
        waitForText("Passkey guidance")
        clickTab("Vault")
        waitForText("Your vault")
        assertBlankNewEditor()
        auditCurrentSensitiveBundle()
    }

    @Test @RequiresDisposableCredential
    fun configuredForegroundInactivityLocksTheActualGraph() {
        clickTab("Settings")
        compose.onNodeWithText("After 5 minutes").performScrollTo().performClick()
        val timeoutStarted = SystemClock.elapsedRealtime()
        compose.onNodeWithText("After 1 minute").performClick()
        assertEquals(AutoLockTimeout.ONE_MINUTE, app.autoLockPreferences.read())
        clickTab("Vault")
        waitForText("Your vault")
        val model = authentication()
        assertEquals(AutoLockTimeout.ONE_MINUTE, model.state.value.autoLockTimeout)
        val session = activeSession()
        compose.waitForIdle()
        val activity = compose.activity as AuditedVaultActivity
        var interactionsBefore = 0
        compose.runOnUiThread { interactionsBefore = activity.userInteractionCount }
        // Leave the production monitor on Android's real clock/main thread while idle.
        compose.mainClock.autoAdvance = false
        try {
            val deadline = SystemClock.elapsedRealtime() + 80_000
            while (!session.isClosed && SystemClock.elapsedRealtime() < deadline) {
                InstrumentationRegistry.getInstrumentation().runOnMainSync {
                    assertTrue(
                        "Inactivity fixture must remain foreground (state=${activity.lifecycle.currentState}, " +
                            "elapsed=${SystemClock.elapsedRealtime() - timeoutStarted}, changing=${activity.isChangingConfigurations}, " +
                            "finishing=${activity.isFinishing}, interactive=${activity.getSystemService(android.os.PowerManager::class.java).isInteractive}, " +
                            "keyguard=${activity.getSystemService(android.app.KeyguardManager::class.java).isKeyguardLocked}, " +
                            "keepScreenOn=${activity.window.attributes.flags and android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON != 0})",
                        activity.lifecycle.currentState == Lifecycle.State.RESUMED,
                    )
                    assertEquals("Unexpected input invalidates the foreground idle interval", interactionsBefore, activity.userInteractionCount)
                }
                SystemClock.sleep(100)
            }
            assertTrue("Real foreground session must close within 80 seconds", session.isClosed)
            InstrumentationRegistry.getInstrumentation().runOnMainSync {
                assertTrue("Timeout must complete in foreground", activity.lifecycle.currentState == Lifecycle.State.RESUMED)
                assertEquals("Idle interval must contain no extra touch/key callbacks", interactionsBefore, activity.userInteractionCount)
            }
        } finally {
            compose.mainClock.autoAdvance = true
        }
        assertTrue("A screen-off/background lock must not stand in for the one-minute timeout", SystemClock.elapsedRealtime() - timeoutStarted >= AutoLockTimeout.ONE_MINUTE.durationMillis)
        waitForText("Vault locked")
        compose.onNodeWithText("Search accounts").assertDoesNotExist()
        assertNull(authentication().activeSessionOrNull())
        unlockThroughUi()
        assertEquals(2, runBlocking { app.createVaultRepository(activeSession()).listSummaries("").size })
    }

    private fun addDraft() {
        // At 2x text in a phone-sized landscape viewport the button may not yet be
        // composed by LazyColumn. Scroll the list index first, then resolve the node.
        compose.onNode(hasScrollToIndexAction()).performScrollToIndex(2)
        compose.onNodeWithText("Add account").assertIsDisplayed().performClick()
        field("Site or account name").performTextReplacement(VaultUiCanaries.TITLE)
        field("Username or email").performTextReplacement(VaultUiCanaries.USERNAME)
        field("Password").performTextReplacement(VaultUiCanaries.PASSWORD)
        field("Notes (optional)").performTextReplacement(VaultUiCanaries.NOTES)
    }

    private fun assertBlankNewEditor() {
        compose.onNodeWithText("Add account").performScrollTo().performClick()
        for (label in listOf("Site or account name", "Username or email", "Password", "Notes (optional)")) {
            field(label).assert(SemanticsMatcher.expectValue(SemanticsProperties.EditableText, androidx.compose.ui.text.AnnotatedString("")))
        }
    }

    private fun auditCurrentSensitiveBundle() {
        compose.runOnIdle { (compose.activity as AuditedVaultActivity).captureSavedStateForAudit() }
        assertTrue(app.savedStateAudit.captures > 0)
        assertFalse("Sensitive canaries must not enter saved UI state", app.savedStateAudit.foundCanary)
    }

    private fun authentication(): AuthenticationViewModel {
        var model: AuthenticationViewModel? = null
        compose.runOnIdle { model = ViewModelProvider(compose.activity)[AuthenticationViewModel::class.java] }
        return checkNotNull(model)
    }
    private fun activeSession(): VaultSession {
        val model = authentication()
        var session: VaultSession? = null
        compose.runOnIdle { session = model.activeSessionOrNull() }
        return checkNotNull(session)
    }

    private fun unlockThroughUi() {
        compose.onNodeWithText("Unlock with screen lock").performScrollTo().performClick()
        approveSystemPrompt()
        val model = authentication()
        compose.waitUntil(callbackSeconds * 1_000) { model.state.value.screen == AuthenticationScreen.UNLOCKED }
        waitForText("Your vault")
    }

    private fun searchThroughUi(query: String) {
        val search = field("Search accounts")
        search.performTextReplacement(query)
        // Platform IMEs may add composing/style annotations. Query correctness is
        // exact character equality, independent of those presentation annotations.
        search.assert(SemanticsMatcher("Exact search query characters") {
            it.config.getOrNull(SemanticsProperties.EditableText)?.text == query
        })
        // Search results are virtualized below the field/actions; settle the viewport after IME input.
        compose.runOnUiThread {
            val activity = compose.activity
            WindowCompat.getInsetsController(activity.window, activity.window.decorView).hide(WindowInsetsCompat.Type.ime())
        }
    }

    private fun field(label: String) = compose.onNode(hasText(label) and hasSetTextAction()).performScrollTo()
    private fun imeIsVisible(): Boolean {
        var visible = false
        compose.runOnUiThread {
            visible = ViewCompat.getRootWindowInsets(compose.activity.window.decorView)
                ?.isVisible(WindowInsetsCompat.Type.ime()) == true
        }
        return visible
    }

    private fun dismissKeyboard() {
        if (imeIsVisible()) {
            // Assert the visible result, not UiAutomator's version-dependent injection
            // return flag. A failed dismissal still fails the bounded condition below.
            UiDevice.getInstance(InstrumentationRegistry.getInstrumentation()).pressBack()
            compose.waitUntil(10_000) { !imeIsVisible() }
            compose.waitForIdle()
        }
    }

    private fun clickTab(label: String) {
        // Navigation reappears when the user dismisses the editing keyboard.
        dismissKeyboard()
        val tab = hasText(label) and hasClickAction()
        compose.waitUntil(10_000) { compose.onAllNodes(tab).fetchSemanticsNodes().size == 1 }
        compose.onNode(tab).assertIsDisplayed().performClick()
    }
    private fun waitForText(text: String, substring: Boolean = false) {
        compose.waitUntil(15_000) { compose.onAllNodesWithText(text, substring = substring).fetchSemanticsNodes().isNotEmpty() }
    }

    private fun approveSystemPrompt() {
        val syntheticPin = pin ?: run {
            InstrumentationRegistry.getInstrumentation().sendStatus(5, Bundle().apply { putString("manual_stage", "approve-android-authentication-on-device") })
            return
        }
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val device = UiDevice.getInstance(instrumentation)
        val deadline = SystemClock.elapsedRealtime() + 20_000
        var focused = false
        while (!focused && SystemClock.elapsedRealtime() < deadline) {
            focused = ParcelFileDescriptor.AutoCloseInputStream(instrumentation.uiAutomation.executeShellCommand("dumpsys window displays")).bufferedReader().use { reader ->
                reader.lineSequence().any { "mCurrentFocus=" in it && "BiometricPrompt" in it }
            }
            if (!focused) SystemClock.sleep(100)
        }
        assertTrue("System credential prompt did not receive focus", focused)
        device.waitForIdle()
        SystemClock.sleep(500)
        syntheticPin.forEach { assertTrue("System input injection failed", device.pressKeyCode(KeyEvent.KEYCODE_0 + it.digitToInt())) }
        assertTrue("System confirmation injection failed", device.pressKeyCode(KeyEvent.KEYCODE_ENTER))
    }
}
