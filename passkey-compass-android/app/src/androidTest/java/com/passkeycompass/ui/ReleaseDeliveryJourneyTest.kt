package com.passkeycompass.ui

import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import android.os.SystemClock
import android.view.KeyEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.StaleObjectException
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until
import com.passkeycompass.security.RequiresDisposableCredential
import java.security.MessageDigest
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Drives the separately installed, non-debuggable R8 release through accessibility only.
 * No app classes, private-file access, substitute authentication or test-only release hooks.
 * Run create, install the next same-certificate APK/splits with -r, then run verify.
 */
@RunWith(AndroidJUnit4::class)
class ReleaseDeliveryJourneyTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val arguments = InstrumentationRegistry.getArguments()
    private val device = UiDevice.getInstance(instrumentation)

    @RequiresDisposableCredential
    @Test fun signedDeliveryAndUpdatePreserveAnAuthenticatedVault() {
        require(Build.HARDWARE in setOf("ranchu", "goldfish")) { "Release rehearsal requires a disposable emulator" }
        val avd = device.executeShellCommand("getprop ro.boot.qemu.avd_name").trim().ifEmpty {
            device.executeShellCommand("getprop ro.kernel.qemu.avd_name").trim()
        }
        require(avd in setOf("Compass_P25_API30", "Compass_P25_API35")) { "Select an owned P25 emulator" }
        val phase = arguments.getString("releasePhase")
        require(phase in setOf("create", "verify")) { "Select create or verify" }
        val pin = checkNotNull(arguments.getString("syntheticCredentialPin"))
        require(pin.length in 4..16 && pin.all { it in '0'..'9' })
        val expectedVersion = checkNotNull(arguments.getString("expectedReleaseVersion")).toLong()
        val expectedCertificate = checkNotNull(arguments.getString("releaseTestCertificateSha256"))
        require(expectedCertificate.matches(Regex("[0-9a-f]{64}")))
        // The debug-only manifest grants package visibility to this separate QA UID.
        @Suppress("DEPRECATION")
        val info = instrumentation.targetContext.packageManager.getPackageInfo(TARGET, PackageManager.GET_SIGNING_CERTIFICATES)
        assertEquals("Delivery version", expectedVersion, info.longVersionCode)
        val flags = checkNotNull(info.applicationInfo).flags
        assertEquals("Must exercise the non-debuggable release", 0, flags and ApplicationInfo.FLAG_DEBUGGABLE)
        assertEquals("Release must not be testOnly", 0, flags and ApplicationInfo.FLAG_TEST_ONLY)
        val certificates = checkNotNull(info.signingInfo).apkContentsSigners
        assertEquals(1, certificates.size)
        val actualCertificate = MessageDigest.getInstance("SHA-256").digest(certificates.single().toByteArray())
            .joinToString("") { "%02x".format(it) }
        assertEquals("Only the supplied rehearsal certificate is allowed", expectedCertificate, actualCertificate)

        coldLaunch()
        if (phase == "create") {
            // An existing vault fails this prerequisite; this fixture never erases app data.
            waitFor(By.text("Private vault. On your phone."))
            click("Continue")
            click("Phone screen lock")
            click("Use phone screen lock")
            approveCredential(pin)
            waitFor(By.text("Your vault"))
            click("Add account")
            setField("Site or account name", TITLE)
            setField("Username or email", USERNAME)
            setField("Password", PASSWORD)
            // UiAutomator setText may populate an unfocused field without showing
            // the IME. An unconditional Back would leave the editor in that case.
            if (device.executeShellCommand("dumpsys input_method").contains("mInputShown=true")) device.pressBack()
            click("Save account")
            waitFor(By.text(TITLE))
            coldLaunch()
        }

        waitFor(By.text("Vault locked"))
        click("Unlock with screen lock")
        approveCredential(pin)
        waitFor(By.text("Your vault"))
        click(TITLE)
        waitFor(By.text(USERNAME))
        clickDescription("Show password")
        assertTrue("Exact synthetic password survives authenticated cold reopening", device.wait(Until.hasObject(By.text(PASSWORD)), 15_000))
        clickDescription("Hide password")
        waitFor(By.desc("Show password"))
        assertTrue("Password is hidden again", device.wait(Until.gone(By.text(PASSWORD)), 5_000))
        click("Back")
        waitFor(By.text("Your vault"))
        click("Settings")
        waitFor(By.text("Preferred unlock"))
        click("Lock vault")
        waitFor(By.text("Vault locked"))
    }

    private fun coldLaunch() {
        device.executeShellCommand("am force-stop $TARGET")
        device.executeShellCommand("am start -W -n $TARGET/com.passkeycompass.MainActivity")
    }

    private fun setField(label: String, value: String) {
        // Compose exposes the label either on the editable node or as its descendant.
        repeat(8) {
            device.waitForIdle()
            try {
                device.findObjects(By.clazz("android.widget.EditText")).firstOrNull {
                    it.text == label || it.contentDescription == label || it.hasObject(By.text(label))
                }?.let { it.text = value; return }
            } catch (_: StaleObjectException) {
                return@repeat // Recomposition replaced the node; reacquire before setting.
            }
            device.swipe(device.displayWidth / 2, device.displayHeight * 3 / 4, device.displayWidth / 2, device.displayHeight / 3, 25)
        }
        error("Required editor field is unavailable: $label")
    }

    private fun click(text: String) {
        repeat(8) {
            device.waitForIdle()
            device.wait(Until.hasObject(By.text(text)), 1_500)
            val root = instrumentation.uiAutomation.rootInActiveWindow
            if (root != null) {
                // Walk virtual Compose descendants: framework find-by-text does not
                // reliably enumerate them on every API level.
                val pending = ArrayDeque<AccessibilityNodeInfo>()
                pending.add(root)
                var visited = 0
                while (pending.isNotEmpty() && visited++ < 1_024) {
                    val node = pending.removeFirst()
                    if (node.packageName?.toString() == TARGET && node.text?.toString() == text) {
                        var target: AccessibilityNodeInfo? = node
                        while (target != null && !target.isClickable) target = target.parent
                        val action = target
                        if (action != null && action.isVisibleToUser && action.isEnabled &&
                            action.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return
                    }
                    repeat(node.childCount) { index -> node.getChild(index)?.let(pending::addLast) }
                }
            }
            device.swipe(device.displayWidth / 2, device.displayHeight * 3 / 4, device.displayWidth / 2, device.displayHeight / 3, 25)
        }
        error("Required public action is unavailable: $text")
    }

    private fun clickDescription(description: String) = waitFor(By.desc(description)).click()

    private fun waitFor(selector: BySelector): UiObject2 =
        checkNotNull(device.wait(Until.findObject(selector), 20_000)) {
            "Required release UI state is unavailable (locked=${device.hasObject(By.text("Vault locked"))}, " +
                "vault=${device.hasObject(By.text("Your vault"))}, systemInput=${device.hasObject(By.pkg("com.android.systemui").clazz("android.widget.EditText"))})"
        }

    private fun approveCredential(pin: String) {
        val deadline = SystemClock.elapsedRealtime() + 20_000
        var focusedPrompt = false
        while (!focusedPrompt && SystemClock.elapsedRealtime() < deadline) {
            focusedPrompt = device.executeShellCommand("dumpsys window displays").lineSequence()
                .any { it.contains("mCurrentFocus=") && it.contains("BiometricPrompt") }
            if (!focusedPrompt) SystemClock.sleep(100)
        }
        assertTrue("Android must own credential input", focusedPrompt)
        device.waitForIdle()
        SystemClock.sleep(500)
        pin.forEach { assertTrue(device.pressKeyCode(KeyEvent.KEYCODE_0 + it.digitToInt())) }
        assertTrue(device.pressKeyCode(KeyEvent.KEYCODE_ENTER))
    }

    private companion object {
        const val TARGET = "com.passkeycompass"
        const val TITLE = "Delivery rehearsal account"
        const val USERNAME = "delivery@example.test"
        const val PASSWORD = "Synthetic-Delivery-Only-834!"
    }
}
