package com.passkeycompass.security

import android.app.KeyguardManager
import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.ComponentName
import android.content.Intent
import android.os.Build
import android.os.SystemClock
import android.view.WindowManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import com.passkeycompass.MainActivity
import com.passkeycompass.application.PasskeyCompassApplication
import com.passkeycompass.core.security.session.VaultSession
import com.passkeycompass.domain.UnlockMethod
import com.passkeycompass.domain.VaultAccessState
import com.passkeycompass.security.authentication.DeviceAuthenticator
import com.passkeycompass.security.clipboard.SensitiveClipboard
import com.passkeycompass.ui.authentication.AuthenticationScreen
import com.passkeycompass.ui.authentication.AuthenticationViewModel
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

/** Fake authorization exercises the real Activity boundary; it never opens or writes a vault. */
@RunWith(AndroidJUnit4::class)
class PlatformSecurityInstrumentedTest {
    @Test fun secureWindowAndActivityStopRevokeOwnedSession() {
        val session = VaultSession.open(ByteArray(VaultSession.KEY_BYTES) { 19 })
        lateinit var model: AuthenticationViewModel
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                assertTrue(activity.window.attributes.flags and WindowManager.LayoutParams.FLAG_SECURE != 0)
                model = ViewModelProvider(activity)[AuthenticationViewModel::class.java]
                model.refreshAccess(VaultAccessState.Locked)
                model.authenticate(object : DeviceAuthenticator {
                    override fun authenticate(method: UnlockMethod, operation: DeviceAuthenticator.Operation, onResult: (DeviceAuthenticator.Result) -> Unit): DeviceAuthenticator.Cancellation {
                        onResult(DeviceAuthenticator.Result.Success(session))
                        return DeviceAuthenticator.Cancellation {}
                    }
                })
                // Keep the graph outside UNLOCKED: this test has no repository/storage capability.
                model.changeUnlockMethod()
                assertSame(session, model.activeSessionForTest())
            }
            scenario.moveToState(Lifecycle.State.CREATED)
            assertTrue(session.isClosed)
            assertEquals(AuthenticationScreen.LOCKED, model.state.value.screen)
            assertNull(model.state.value.navigationSession)
            scenario.moveToState(Lifecycle.State.RESUMED)
            scenario.onActivity { assertNull(model.activeSessionOrNull()) }
        }
        session.close()
    }

    @Test fun stoppedActivityCancelsPromptAndClosesLateSuccess() {
        lateinit var model: AuthenticationViewModel
        var cancelled = false
        lateinit var deliver: (DeviceAuthenticator.Result) -> Unit
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                model = ViewModelProvider(activity)[AuthenticationViewModel::class.java]
                model.refreshAccess(VaultAccessState.Locked)
                model.authenticate(object : DeviceAuthenticator {
                    override fun authenticate(method: UnlockMethod, operation: DeviceAuthenticator.Operation, onResult: (DeviceAuthenticator.Result) -> Unit): DeviceAuthenticator.Cancellation {
                        deliver = onResult
                        return DeviceAuthenticator.Cancellation { cancelled = true }
                    }
                })
            }
            scenario.moveToState(Lifecycle.State.CREATED)
            val late = VaultSession.open(ByteArray(VaultSession.KEY_BYTES) { 23 })
            InstrumentationRegistry.getInstrumentation().runOnMainSync { deliver(DeviceAuthenticator.Result.Success(late)) }
            assertTrue(cancelled)
            assertTrue(late.isClosed)
            assertNull(model.state.value.navigationSession)
        }
    }

    @Test fun sensitiveClipboardClearsItsClipButPreservesAReplacement() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            var focused = false
            val deadline = SystemClock.elapsedRealtime() + 20_000
            while (!focused && SystemClock.elapsedRealtime() < deadline) {
                scenario.onActivity { focused = it.hasWindowFocus() }
                if (!focused) SystemClock.sleep(100)
            }
            assertTrue("Clipboard test needs a foreground focused Activity", focused)
            scenario.onActivity { activity ->
                val clipboard = activity.getSystemService(ClipboardManager::class.java)
                val adapter = SensitiveClipboard(activity)
                try {
                     assertTrue(adapter.copyPassword("synthetic-clipboard-password"))
                    val description = checkNotNull(clipboard.primaryClipDescription)
                    if (Build.VERSION.SDK_INT >= 33) assertTrue(description.extras!!.getBoolean(ClipDescription.EXTRA_IS_SENSITIVE))
                    assertFalse(description.label.toString().contains("synthetic-clipboard-password"))
                     assertTrue(adapter.clearIfOwned())
                    assertFalse(clipboard.hasPrimaryClip())
                     assertTrue(adapter.copyPassword("another-synthetic-password"))
                    clipboard.setPrimaryClip(ClipData.newPlainText("test-replacement", "synthetic replacement"))
                     assertTrue(adapter.clearIfOwned())
                    assertEquals("synthetic replacement", clipboard.primaryClip!!.getItemAt(0).text.toString())
                } finally { adapter.clearIfOwned(); clipboard.clearPrimaryClip() }
            }
        }
    }

    @Test fun sensitiveClipboardRemainsPasteableAfterActivityStops() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val device = UiDevice.getInstance(instrumentation)
        val receiverPackage = instrumentation.context.packageName
        val receiverUid = instrumentation.targetContext.packageManager.getApplicationInfo(receiverPackage, 0).uid
        assertNotEquals("Receiver must be a different application UID", instrumentation.targetContext.applicationInfo.uid, receiverUid)
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            awaitFocus(scenario)
            scenario.onActivity { activity ->
                val runningApp = activity.application as PasskeyCompassApplication
                assertTrue(runningApp.sensitiveClipboard.copyRecoveryKey("synthetic-recovery-key"))
                activity.startActivity(Intent().apply {
                    component = ComponentName(receiverPackage, ClipboardReceiverActivity::class.java.name)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                })
            }
            try {
                assertTrue(device.wait(Until.hasObject(By.text("Receiver UID: $receiverUid")), 20_000))
                val deadline = SystemClock.elapsedRealtime() + 10_000
                while (scenario.state != Lifecycle.State.CREATED && SystemClock.elapsedRealtime() < deadline) SystemClock.sleep(100)
                assertEquals("Source must be stopped while recipient pastes", Lifecycle.State.CREATED, scenario.state)
                checkNotNull(device.wait(Until.findObject(By.text("Paste synthetic clipboard")), 10_000)).click()
                assertTrue("External editable field must receive the synthetic key",
                    device.wait(Until.hasObject(By.desc("Synthetic clipboard receiver").text("synthetic-recovery-key")), 10_000))
                checkNotNull(device.findObject(By.text("Return to source"))).click()
                awaitFocus(scenario)
            } finally {
                if (device.hasObject(By.pkg(receiverPackage))) device.pressBack()
                scenario.moveToState(Lifecycle.State.RESUMED)
                scenario.onActivity { activity ->
                    (activity.application as PasskeyCompassApplication).sensitiveClipboard.clearIfOwned()
                }
            }
        }
    }

    @RequiresExtendedClipboardWait
    @Test fun recoveryKeyOutlivesPasswordWindowAndExpiresWhileFocused() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            awaitFocus(scenario)
            scenario.onActivity { activity ->
                activity.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                assertTrue((activity.application as PasskeyCompassApplication).sensitiveClipboard.copyRecoveryKey("synthetic-expiring-key"))
            }
            SystemClock.sleep(65_000)
            scenario.onActivity { activity ->
                assertTrue(activity.hasWindowFocus())
                assertEquals("synthetic-expiring-key", activity.getSystemService(ClipboardManager::class.java).primaryClip?.getItemAt(0)?.text?.toString())
            }
            awaitClipboardEmpty(scenario, 250_000)
        }
    }

    @RequiresExtendedClipboardWait
    @Test fun passwordTimerExpiresButPreservesReplacementContent() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            awaitFocus(scenario)
            scenario.onActivity { activity ->
                activity.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                assertTrue((activity.application as PasskeyCompassApplication).sensitiveClipboard.copySensitive("synthetic-expiring-password"))
            }
            awaitClipboardEmpty(scenario, 75_000)
            awaitFocus(scenario)
            scenario.onActivity { activity ->
                val adapter = (activity.application as PasskeyCompassApplication).sensitiveClipboard
                val copied = adapter.copySensitive("synthetic-replaced-password")
                assertTrue("Second clipboard write must be accepted (focused=${activity.hasWindowFocus()}, lifecycle=${activity.lifecycle.currentState})", copied)
                activity.getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText("test-replacement", "synthetic replacement"))
            }
            try {
                SystemClock.sleep(65_000)
                awaitFocus(scenario)
                scenario.onActivity { activity ->
                    assertTrue(activity.hasWindowFocus())
                    assertEquals("synthetic replacement", activity.getSystemService(ClipboardManager::class.java).primaryClip?.getItemAt(0)?.text?.toString())
                }
            } finally {
                scenario.onActivity { it.getSystemService(ClipboardManager::class.java).clearPrimaryClip() }
            }
        }
    }

    private fun awaitClipboardEmpty(scenario: ActivityScenario<MainActivity>, timeout: Long) {
        val deadline = SystemClock.elapsedRealtime() + timeout
        var emptySince: Long? = null
        var verifiedEmpty = false
        while (!verifiedEmpty && SystemClock.elapsedRealtime() < deadline) {
            scenario.onActivity { activity ->
                assertEquals("Expiry must keep the Activity resumed", Lifecycle.State.RESUMED, activity.lifecycle.currentState)
                // Android denies clipboard reads behind the keyguard or without window
                // focus. A denied read must never count as successful secret expiry.
                if (canObserveClipboard(activity) && !activity.getSystemService(ClipboardManager::class.java).hasPrimaryClip()) {
                    val now = SystemClock.elapsedRealtime()
                    if (emptySince == null) emptySince = now
                    verifiedEmpty = now - checkNotNull(emptySince) >= 2_000
                } else {
                    emptySince = null
                }
            }
            if (!verifiedEmpty) SystemClock.sleep(250)
        }
        assertTrue("Owned clip must expire and be observed with unlocked window focus within its timer window", verifiedEmpty)
    }

    private fun canObserveClipboard(activity: MainActivity): Boolean {
        val keyguard = activity.getSystemService(KeyguardManager::class.java)
        return activity.hasWindowFocus() && !keyguard.isDeviceLocked && !keyguard.isKeyguardLocked
    }

    private fun awaitFocus(scenario: ActivityScenario<MainActivity>) {
        val deadline = SystemClock.elapsedRealtime() + 20_000
        var focused = false
        while (!focused && SystemClock.elapsedRealtime() < deadline) {
            scenario.onActivity { focused = canObserveClipboard(it) }
            if (!focused) SystemClock.sleep(100)
        }
        val foreground = if (focused) "source" else UiDevice.getInstance(InstrumentationRegistry.getInstrumentation()).currentPackageName
        assertTrue("Clipboard test requires foreground window focus (foreground=$foreground, lifecycle=${scenario.state})", focused)
    }

    // CHANGE_UNLOCK intentionally hides the active session from graph consumers.
    private fun AuthenticationViewModel.activeSessionForTest(): VaultSession? {
        back()
        val session = activeSessionOrNull()
        changeUnlockMethod()
        return session
    }
}
