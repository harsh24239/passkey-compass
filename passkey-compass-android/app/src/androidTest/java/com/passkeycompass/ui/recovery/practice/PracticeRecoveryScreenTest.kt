package com.passkeycompass.ui.recovery.practice

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.saveable.LocalSaveableStateRegistry
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.passkeycompass.data.backup.practice.SamplePracticeBackup
import com.passkeycompass.data.backup.practice.SamplePracticeSource
import com.passkeycompass.ui.theme.PasskeyCompassTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Isolated sample UI host. No production vault, providers, local keys or readiness are supplied. */
@RunWith(AndroidJUnit4::class)
class PracticeRecoveryScreenTest {
    @get:Rule val compose = createComposeRule()
    private var model = PracticeRecoveryViewModel()
    private var exits = 0

    @After fun cleanup() { compose.runOnIdle { model.clear() } }

    private fun showPractice() {
        compose.setContent {
            PasskeyCompassTheme {
                CompositionLocalProvider(LocalSaveableStateRegistry provides null) {
                    PracticeRecoveryScreen(model) { exits++ }
                }
            }
        }
    }

    @Test
    fun sampleWalkthroughAuthenticatesBeforePreviewAndDoesNotClaimRealKitReadiness() {
        showPractice()
        compose.onNodeWithText("Start sample walkthrough").performScrollTo().performClick()
        compose.waitUntil(10_000) { model.state.value.step == PracticeStep.CHOOSE_FILE }
        val keyPattern = Regex("[A-Z2-7]{5}(-[A-Z2-7]{5}){10}")
        val keyNode = compose.onNode(SemanticsMatcher("Displayed synthetic sample key") { node ->
            node.config.getOrNull(SemanticsProperties.Text)?.any { keyPattern.matches(it.text) } == true
        })
        val sampleKey = keyNode.fetchSemanticsNode().config[SemanticsProperties.Text].single().text
        compose.onNodeWithText("Sample mail").assertDoesNotExist()
        compose.onNodeWithText("I've noted the key · Choose sample backup").performScrollTo().performClick()
        keyNode.assertDoesNotExist()
        compose.onNodeWithText("Sample recovery key only").performScrollTo().performTextInput("invalid sample key")
        compose.onNodeWithText("Open sample backup").performScrollTo().performClick()
        compose.waitUntil(10_000) { model.state.value.problem == PracticeProblem.INVALID_KEY }
        compose.onNodeWithText("Sample mail").assertDoesNotExist()
        compose.onNodeWithText("Sample recovery key only").performScrollTo().performTextInput(sampleKey)
        compose.onNodeWithText("Open sample backup").performScrollTo().performClick()
        compose.waitUntil(10_000) { model.state.value.step == PracticeStep.REVIEW }
        compose.onNodeWithText("Sample mail").assertExists()
        compose.onNodeWithText("Sample shopping").assertExists()
        compose.onNodeWithText("Finish walkthrough").performScrollTo().performClick()
        compose.onNodeWithText("Practice did not create, update or test your real recovery kit.", substring = true).assertExists()
        compose.onNodeWithText("Back to your recovery plan").performScrollTo().performClick()
        compose.runOnIdle {
            assertEquals(1, exits)
            assertEquals(PracticeStep.INTRO, model.state.value.step)
            assertNull(model.state.value.preview)
        }
    }

    @Test
    fun leavingPracticeClearsInputAndOwnedSampleBytes() {
        var owned: ByteArray? = null
        model = PracticeRecoveryViewModel(source = SamplePracticeSource {
            SamplePracticeBackup().createSample().also { owned = it.encryptedBackup }
        })
        showPractice()
        compose.onNodeWithText("Start sample walkthrough").performScrollTo().performClick()
        compose.waitUntil(10_000) { model.state.value.step == PracticeStep.CHOOSE_FILE }
        compose.onNodeWithText("I've noted the key · Choose sample backup").performScrollTo().performClick()
        compose.onNodeWithText("Sample recovery key only").performScrollTo().performTextInput("synthetic sample input")
        compose.onNodeWithText("Leave practice").performScrollTo().performClick()
        compose.runOnIdle {
            assertEquals(1, exits)
            assertEquals("", model.state.value.enteredSampleKey)
            assertNull(model.state.value.preview)
            assertNull(model.state.value.sampleKeyDisplay)
            assertTrue(owned!!.all { it == 0.toByte() })
        }
    }

    @Test
    fun recreatingCompositionAbortsSampleAndDoesNotRestoreKeyInput() {
        val restoration = StateRestorationTester(compose)
        restoration.setContent {
            PasskeyCompassTheme {
                CompositionLocalProvider(LocalSaveableStateRegistry provides null) {
                    PracticeRecoveryScreen(model) { exits++ }
                }
            }
        }
        compose.onNodeWithText("Start sample walkthrough").performScrollTo().performClick()
        compose.waitUntil(10_000) { model.state.value.step == PracticeStep.CHOOSE_FILE }
        compose.onNodeWithText("I've noted the key · Choose sample backup").performScrollTo().performClick()
        compose.onNodeWithText("Sample recovery key only").performScrollTo().performTextInput("synthetic input for recreation")
        restoration.emulateSavedInstanceStateRestore()
        compose.onNodeWithText("Start sample walkthrough").assertExists()
        compose.runOnIdle {
            assertEquals(PracticeStep.INTRO, model.state.value.step)
            assertEquals("", model.state.value.enteredSampleKey)
            assertNull(model.state.value.sampleKeyDisplay)
            assertNull(model.state.value.preview)
        }
    }
}
