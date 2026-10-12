package com.passkeycompass.ui

import android.content.res.Configuration
import android.os.Bundle
import android.view.WindowManager
import androidx.lifecycle.ViewModelProvider
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.passkeycompass.MainActivity
import com.passkeycompass.ui.authentication.AuthenticationViewModel
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Real window/system configuration, on an empty isolated test installation. */
@RunWith(AndroidJUnit4::class)
class PublicLayoutInstrumentedTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun publicActionsAndUnlockChoicesRemainReachableInTheDeviceConfiguration() {
        val configuration = compose.activity.resources.configuration
        val arguments = InstrumentationRegistry.getArguments()
        arguments.getString("expectedFontScale")?.let { assertEquals(it.toFloat(), configuration.fontScale, 0.01f) }
        arguments.getString("expectedOrientation")?.let {
            assertEquals(if (it == "landscape") Configuration.ORIENTATION_LANDSCAPE else Configuration.ORIENTATION_PORTRAIT, configuration.orientation)
        }
        InstrumentationRegistry.getInstrumentation().sendStatus(5, Bundle().apply {
            putFloat("layout_font_scale", configuration.fontScale)
            putInt("layout_orientation", configuration.orientation)
            putInt("layout_width_dp", configuration.screenWidthDp)
            putInt("layout_height_dp", configuration.screenHeightDp)
        })
        compose.runOnUiThread {
            compose.activity.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        try {
            compose.waitUntil(10_000) {
                compose.onAllNodesWithText("Private vault. On your phone.").fetchSemanticsNodes().size == 1
            }
        } catch (failure: ComposeTimeoutException) {
            // Report only public state; never dump vault text or erase an existing fixture.
            var state = "unknown"
            compose.runOnUiThread {
                state = "screen=${ViewModelProvider(compose.activity)[AuthenticationViewModel::class.java].state.value.screen}, " +
                    "lifecycle=${compose.activity.lifecycle.currentState}, focused=${compose.activity.hasWindowFocus()}"
            }
            throw AssertionError("Welcome prerequisite failed: $state", failure)
        }
        compose.onNodeWithText("Private vault. On your phone.").assertExists()
        action("Verify an existing backup").performScrollTo().assertIsDisplayed().assertHeightIsAtLeast(48.dp)
        action("Privacy and open-source notices").performScrollTo().assertIsDisplayed().performClick()
        compose.onNodeWithText("Local data and privacy").assertExists()
        action("Back").assertIsDisplayed().assertHeightIsAtLeast(48.dp).performClick()
        action("Continue").performScrollTo().assertIsDisplayed().assertHeightIsAtLeast(48.dp).performClick()
        compose.onNodeWithText("Phone screen lock").performScrollTo()
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton))
            .assertHeightIsAtLeast(48.dp).performClick().assertIsSelected()
        compose.onNodeWithText("Fingerprint or face").assertIsNotSelected()
        action("Use phone screen lock").performScrollTo().assertIsDisplayed().assertIsEnabled().assertHeightIsAtLeast(48.dp)
    }

    private fun action(text: String) = compose.onNode(hasText(text) and hasClickAction())
}
