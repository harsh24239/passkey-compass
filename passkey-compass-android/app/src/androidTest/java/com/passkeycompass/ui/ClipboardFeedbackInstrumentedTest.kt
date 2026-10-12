package com.passkeycompass.ui

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.passkeycompass.data.backup.BackupDestination
import com.passkeycompass.data.backup.BackupKitSource
import com.passkeycompass.data.backup.BackupRestoreService
import com.passkeycompass.data.backup.PortableBackupContainer
import com.passkeycompass.domain.vault.*
import com.passkeycompass.ui.recovery.RecoveryScreen
import com.passkeycompass.ui.recovery.RecoveryStep
import com.passkeycompass.ui.recovery.RecoveryViewModel
import com.passkeycompass.ui.theme.PasskeyCompassTheme
import com.passkeycompass.ui.vault.AccountDetailScreen
import com.passkeycompass.ui.vault.VaultEditorViewModel
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Synthetic isolated screen fixtures; no production vault or document provider is supplied. */
@RunWith(AndroidJUnit4::class)
class ClipboardFeedbackInstrumentedTest {
    @get:Rule val compose = createComposeRule()

    @Test fun passwordCopyShowsOnlyConfirmedSuccessAndAllowsRetry() {
        val model = VaultEditorViewModel(object : VaultRepository {
            override suspend fun listSummaries(query: String): List<VaultEntrySummary> = error("Unused fixture action")
            override suspend fun get(id: VaultEntryId): VaultEntry? = error("Unused fixture action")
            override suspend fun save(entry: VaultEntry) = error("Unused fixture action")
            override suspend fun delete(id: VaultEntryId) = error("Unused fixture action")
        })
        var accepted = false
        var attempts = 0
        compose.setContent {
            PasskeyCompassTheme {
                AccountDetailScreen(model, {}, {}, {}, onCopyPassword = {
                    assertEquals("synthetic-screen-password", it)
                    attempts++
                    accepted
                })
            }
        }
        try {
            compose.runOnIdle { model.setTitle("Synthetic account"); model.setPassword("synthetic-screen-password") }
            action("Copy password").performScrollTo().performClick()
            compose.onNodeWithText("Password copy not confirmed").assertExists()
            compose.onNodeWithText("Password copied").assertDoesNotExist()
            compose.runOnIdle { accepted = true }
            action("Copy password").performScrollTo().performClick()
            compose.onNodeWithText("Password copied").assertExists()
            compose.onNodeWithText("Password copy not confirmed").assertDoesNotExist()
            compose.runOnIdle { accepted = false }
            action("Password copied").performScrollTo().performClick()
            compose.onNodeWithText("Password copy not confirmed").assertExists()
            compose.onNodeWithText("Password copied").assertDoesNotExist()
            compose.runOnIdle { assertEquals(3, attempts) }
        } finally { compose.runOnIdle { model.clear() } }
    }

    @Test fun recoveryClearFailureKeepsRetryAndNeverClaimsTheKeyWasCleared() {
        val model = RecoveryViewModel(
            BackupKitSource { key -> PortableBackupContainer.create(byteArrayOf(0x50, 0x43, 0x56, 0x53, 1, 0, 0, 0, 0), key) },
            BackupDestination { _, _, _ -> },
            BackupRestoreService(),
        )
        var cleared = false
        var attempts = 0
        compose.setContent {
            PasskeyCompassTheme {
                RecoveryScreen(model, {}, {}, { true }, {
                    attempts++
                    cleared
                }, {})
            }
        }
        try {
            compose.runOnIdle { model.createKit("synthetic-in-memory-destination") }
            compose.waitUntil(10_000) { model.state.value.step == RecoveryStep.SHOW_KEY }
            action("Copy recovery key").performScrollTo().performClick()
            action("Clear copied key now").performScrollTo().performClick()
            compose.onNodeWithText("Android did not confirm clearing the copied key. Try clearing again.").assertExists()
            compose.onNodeWithText("The app-owned clipboard entry is no longer present.", substring = true).assertDoesNotExist()
            compose.runOnIdle { cleared = true }
            action("Clear copied key now").performScrollTo().performClick()
            compose.onNodeWithText("The app-owned clipboard entry is no longer present.", substring = true).assertExists()
            compose.onNodeWithText("Android did not confirm clearing the copied key. Try clearing again.").assertDoesNotExist()
            action("Clear copied key now").assertDoesNotExist()
            action("Copy recovery key").assertExists()
            compose.runOnIdle { assertEquals(2, attempts) }
        } finally { compose.runOnIdle { model.clear() } }
    }

    private fun action(text: String) = compose.onNode(hasText(text) and hasClickAction())
}
