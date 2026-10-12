package com.passkeycompass.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.LocalSaveableStateRegistry
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.passkeycompass.domain.UnlockMethod
import com.passkeycompass.domain.AutoLockTimeout
import com.passkeycompass.data.vault.VaultCleanup
import com.passkeycompass.data.vault.CleanupPlan
import com.passkeycompass.data.vault.CleanupResult
import com.passkeycompass.ui.settings.SettingsScreen
import com.passkeycompass.ui.settings.VaultMaintenanceViewModel
import com.passkeycompass.ui.authentication.LockedScreen
import com.passkeycompass.ui.authentication.UnlockSetupScreen
import com.passkeycompass.ui.components.CompassBottomBar
import com.passkeycompass.ui.onboarding.WelcomeScreen
import com.passkeycompass.ui.passkeys.PasskeysScreen
import com.passkeycompass.ui.theme.PasskeyCompassTheme
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GuidanceAccessibilityTest {
    @get:Rule val compose = createComposeRule()

    private fun shortLargeText(content: @androidx.compose.runtime.Composable () -> Unit) {
        compose.setContent {
            PasskeyCompassTheme {
                CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, 2f), LocalSaveableStateRegistry provides null) {
                    Box(Modifier.width(320.dp).height(300.dp)) { content() }
                }
            }
        }
    }

    @Test fun firstRunActionsRemainReachableAtDoubleTextSizeOnShortScreen() {
        var continued = false
        var verified = false
        shortLargeText { WelcomeScreen({ continued = true }, { verified = true }) }
        compose.onNodeWithText("Private vault. On your phone.").assertIsDisplayed()
        compose.onNodeWithText("Verify an existing backup").performScrollTo().assertIsDisplayed().performClick()
        compose.onNodeWithText("Continue").performScrollTo().assertHeightIsAtLeast(48.dp).performClick()
        assertTrue(continued && verified)
    }

    @Test fun lockedAlternativeAndExplanationRemainReachable() {
        var alternate = false
        shortLargeText { LockedScreen(UnlockMethod.BIOMETRIC, "Synthetic authentication error", onUnlock = {}, onAlternativeUnlock = { alternate = true }) }
        compose.onNodeWithText("Use phone screen lock instead").performScrollTo().assertIsDisplayed().performClick()
        assertTrue(alternate)
        compose.onNodeWithText("Phone unlock protects this device.", substring = true).performScrollTo().assertIsDisplayed()
    }

    @Test fun radioChoiceAnnouncesItsSelectionAndRemainsAccessible() {
        val choice = mutableStateOf(UnlockMethod.BIOMETRIC)
        shortLargeText { UnlockSetupScreen(choice.value, { choice.value = it }, {}, null, false) }
        compose.onNodeWithText("Fingerprint or face").assertIsSelected()
        compose.onNodeWithText("Phone screen lock").performScrollTo().performClick().assertIsSelected()
        compose.onNodeWithText("Fingerprint or face").assertIsNotSelected()
        compose.onNodeWithText("Use phone screen lock").performScrollTo().assertIsDisplayed()
    }

    @Test fun guidanceKeepsRecoverySeparateAndOpensOnlyAnExplicitOfficialLink() {
        var opened: String? = null
        shortLargeText { PasskeysScreen { opened = it } }
        assertNull(opened)
        compose.onNodeWithText("Plan for another device").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Three different jobs").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Google · passkey help").performScrollTo().performClick()
        assertEquals("https://support.google.com/accounts/answer/13548313", opened)
        compose.onNodeWithText("Microsoft · Windows passkeys").performScrollTo().assertHeightIsAtLeast(48.dp).assertIsDisplayed()
    }

    @Test fun bottomNavigationLabelsStayVisibleAndRemainSelectable() {
        var selected = "vault"
        shortLargeText { CompassBottomBar(selected, onTabSelected = { selected = it }) }
        listOf("Vault", "Recovery", "Passkeys", "Settings").forEach { label ->
            compose.onNodeWithText(label).assertIsDisplayed()
        }
        compose.onNodeWithText("Recovery").performClick()
        assertEquals("recovery", selected)
    }

    @Test fun eraseAcknowledgementRemainsReachableAtDoubleTextSize() {
        var erased = false
        val maintenance = VaultMaintenanceViewModel(object : VaultCleanup {
            override fun inspect(): CleanupPlan = error("Layout fixture cannot inspect storage")
            override fun remove(plan: CleanupPlan, checkCancelled: () -> Unit): CleanupResult = error("Layout fixture cannot erase storage")
        })
        shortLargeText {
            SettingsScreen(UnlockMethod.DEVICE_CREDENTIAL, AutoLockTimeout.FIVE_MINUTES,
                onChangeUnlock = {}, onAutoLockTimeoutChanged = {}, onLock = {},
                onEraseVault = { erased = true }, maintenance = maintenance, onOpenRecovery = {})
        }
        compose.onNodeWithText("Erase local vault").performScrollTo().performClick()
        compose.onNodeWithText("Continue").assertIsNotEnabled()
        val acknowledgement = compose.onNodeWithText("I understand this cannot be undone")
        if (!acknowledgement.isDisplayed()) acknowledgement.performScrollTo()
        acknowledgement.assertIsDisplayed().assertHeightIsAtLeast(48.dp).performClick().assertIsOn()
        compose.onNodeWithText("Continue").assertIsEnabled()
        compose.onNodeWithText("Cancel").assertIsDisplayed().performClick()
        assertFalse(erased)
    }
}
