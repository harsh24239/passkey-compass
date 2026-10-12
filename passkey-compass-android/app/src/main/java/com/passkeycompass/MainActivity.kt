package com.passkeycompass

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.ViewModelProvider
import com.passkeycompass.application.PasskeyCompassApplication
import com.passkeycompass.security.keystore.DeviceUnlockManager
import com.passkeycompass.ui.PasskeyCompassApp
import com.passkeycompass.ui.authentication.AuthenticationViewModel
import com.passkeycompass.ui.theme.PasskeyCompassTheme
import com.passkeycompass.data.backup.BackupRestoreService
import com.passkeycompass.ui.recovery.RecoveryDocumentsViewModel
import com.passkeycompass.ui.recovery.RestoreViewModel

open class MainActivity : FragmentActivity() {
    private val recoveryDocuments by lazy {
        ViewModelProvider(this)[RecoveryDocumentsViewModel::class.java]
    }
    private val restore by lazy {
        val app = application as PasskeyCompassApplication
        ViewModelProvider(this, RestoreViewModel.Factory(app.backupDocumentReader, BackupRestoreService(), deviceUnlockManager))[RestoreViewModel::class.java]
    }
    private val deviceUnlockManager by lazy {
        DeviceUnlockManager(this, (application as PasskeyCompassApplication).localVaultStorage)
    }
    private val authentication by lazy {
        val app = application as PasskeyCompassApplication
        ViewModelProvider(
            this,
            AuthenticationViewModel.Factory(
                initialAccess = deviceUnlockManager.accessState(),
                initialAutoLockTimeout = app.autoLockPreferences.read(),
                onAutoLockTimeoutChanged = app.autoLockPreferences::write,
                initialPreferredMethod = app.localVaultStorage.preferredUnlockMethod(),
            ),
        )[AuthenticationViewModel::class.java]
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent {
            PasskeyCompassTheme {
                PasskeyCompassApp(
                    application = application as PasskeyCompassApplication,
                    authentication = authentication,
                    authenticator = deviceUnlockManager,
                    recoveryDocuments = recoveryDocuments,
                    restore = restore,
                    onRestoreClosed = ::refreshAuthenticationAccess,
                )
            }
        }
    }

    override fun onUserInteraction() {
        authentication.onUserInteraction()
        super.onUserInteraction()
    }

    override fun onStart() {
        super.onStart()
        restore.onStart(deviceUnlockManager)
        refreshAuthenticationAccess()
        authentication.onStart()
    }

    override fun onStop() {
        // Revoke synchronously at the Activity boundary, not after a navigation effect.
        // Do not clear the clipboard here: leaving the app is the normal moment when a
        // user switches to another app to paste a copied password or recovery key. The
        // sensitive clip remains app-owned and is cleared by SensitiveClipboard's timer.
        restore.onBackground()
        authentication.onStop()
        super.onStop()
    }

    private fun refreshAuthenticationAccess() {
        val app = application as PasskeyCompassApplication
        authentication.refreshAccess(deviceUnlockManager.accessState(), app.localVaultStorage.preferredUnlockMethod())
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) (application as PasskeyCompassApplication).sensitiveClipboard.clearExpiredIfOwned()
    }

    override fun onDestroy() {
        (application as PasskeyCompassApplication).sensitiveClipboard.clearIfOwned()
        deviceUnlockManager.cancelAuthentication()
        super.onDestroy()
    }
}
