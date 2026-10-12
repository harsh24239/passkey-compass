package com.passkeycompass.ui.recovery

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.passkeycompass.data.backup.BackupDestination
import com.passkeycompass.data.backup.BackupKitSource
import com.passkeycompass.data.backup.BackupRestoreService
import com.passkeycompass.data.backup.PortableBackupContainer
import com.passkeycompass.ui.theme.PasskeyCompassTheme
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/** Delayed synthetic provider; no real file, vault, credentials or document grant. */
@RunWith(AndroidJUnit4::class)
class RecoveryCancellationInstrumentedTest {
    @get:Rule val compose = createComposeRule()

    @Test fun cancelDuringProviderSaveReturnsControlAndSuppressesLateKeyDisplay() {
        val enteredProvider = CountDownLatch(1)
        val releaseProvider = CountDownLatch(1)
        var encrypted: ByteArray? = null
        val model = RecoveryViewModel(
            BackupKitSource { key -> PortableBackupContainer.create(byteArrayOf(0x50, 0x43, 0x56, 0x53, 1, 0, 0, 0, 0), key) },
            BackupDestination { _, bytes, _ ->
                encrypted = bytes
                enteredProvider.countDown()
                check(releaseProvider.await(20, TimeUnit.SECONDS)) { "Synthetic provider exceeded bounded wait" }
                // Deliberately completes late without cooperating with cancellation.
            },
            BackupRestoreService(),
        )
        compose.setContent {
            PasskeyCompassTheme { RecoveryScreen(model, {}, {}, { false }, { false }, {}) }
        }
        try {
            compose.runOnIdle { model.createKit("synthetic-delayed-destination") }
            assertTrue("Fixture must reach its delayed provider", enteredProvider.await(10, TimeUnit.SECONDS))
            compose.onNode(hasText("Cancel backup creation") and hasClickAction()).performScrollTo().performClick()
            compose.runOnIdle {
                assertEquals(RecoveryStep.IDLE, model.state.value.step)
                assertTrue(model.state.value.creationCancelled)
                assertNull(model.consumeRecoveryKeyDisplay())
            }
            compose.onNodeWithText("Backup creation cancelled.", substring = true).assertExists()
            compose.onNodeWithText("Make a new recovery kit").assertExists()
            releaseProvider.countDown()
            compose.waitUntil(10_000) { checkNotNull(encrypted).all { it == 0.toByte() } }
            compose.runOnIdle {
                assertEquals(RecoveryStep.IDLE, model.state.value.step)
                assertNull(model.consumeRecoveryKeyDisplay())
            }
            compose.onNodeWithText("Copy recovery key").assertDoesNotExist()
        } finally {
            releaseProvider.countDown()
            compose.runOnIdle { model.clear() }
        }
    }
}
