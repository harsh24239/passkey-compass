package com.passkeycompass.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.passkeycompass.ui.settings.AboutScreen
import androidx.compose.runtime.saveable.LocalSaveableStateRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.passkeycompass.domain.UnlockMethod
import com.passkeycompass.data.vault.EncryptedVaultRepository
import com.passkeycompass.application.PasskeyCompassApplication
import com.passkeycompass.navigation.AppDestination
import com.passkeycompass.security.authentication.DeviceAuthenticator
import com.passkeycompass.security.clipboard.SensitiveClipboard
import com.passkeycompass.ui.authentication.AuthenticationScreen
import com.passkeycompass.ui.authentication.AuthenticationUiState
import com.passkeycompass.ui.authentication.AuthenticationViewModel
import com.passkeycompass.ui.authentication.LockedScreen
import com.passkeycompass.ui.authentication.RecoveryRequiredScreen
import com.passkeycompass.ui.authentication.UnlockSetupScreen
import com.passkeycompass.ui.onboarding.WelcomeScreen
import com.passkeycompass.ui.components.CompassBottomBar
import com.passkeycompass.ui.passkeys.PasskeysScreen
import com.passkeycompass.ui.recovery.RecoveryScreen
import com.passkeycompass.ui.recovery.RecoveryViewModel
import com.passkeycompass.ui.recovery.RecoveryDocumentsViewModel
import com.passkeycompass.ui.recovery.RecoveryPicker
import com.passkeycompass.ui.recovery.RestoreViewModel
import com.passkeycompass.ui.recovery.RestoreStep
import com.passkeycompass.ui.recovery.BackupVerificationScreen
import com.passkeycompass.ui.recovery.practice.PracticeRecoveryScreen
import com.passkeycompass.ui.recovery.practice.PracticeRecoveryViewModel
import com.passkeycompass.data.backup.PortableBackupService
import com.passkeycompass.data.backup.BackupRestoreService
import com.passkeycompass.ui.settings.SettingsScreen
import com.passkeycompass.ui.settings.VaultMaintenanceViewModel
import com.passkeycompass.ui.vault.VaultEditorViewModel
import com.passkeycompass.ui.vault.VaultWorkspace
import com.passkeycompass.ui.vault.VaultViewModel

@Composable
fun PasskeyCompassApp(
    application: PasskeyCompassApplication,
    authentication: AuthenticationViewModel,
    authenticator: DeviceAuthenticator,
    recoveryDocuments: RecoveryDocumentsViewModel,
    restore: RestoreViewModel,
    onRestoreClosed: () -> Unit,
) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Box(Modifier.widthIn(max = 840.dp).fillMaxSize()) {
            PasskeyCompassContent(application, authentication, authenticator, recoveryDocuments, restore, onRestoreClosed)
        }
    }
}

@Composable
private fun PasskeyCompassContent(
    application: PasskeyCompassApplication,
    authentication: AuthenticationViewModel,
    authenticator: DeviceAuthenticator,
    recoveryDocuments: RecoveryDocumentsViewModel,
    restore: RestoreViewModel,
    onRestoreClosed: () -> Unit,
) {
    // Do not suspend security-state collection at STOP: remove protected UI on revocation.
    val state by authentication.state.collectAsState()
    val documents by recoveryDocuments.state.collectAsState()
    val restoreState by restore.state.collectAsState()
    var aboutOpen by remember { mutableStateOf(false) }
    LaunchedEffect(restoreState.step) {
        if (restoreState.step == RestoreStep.RESTORED) authentication.onVaultRestored(restoreState.selectedMethod)
    }
    // Register OUTSIDE the authenticated graph: Android stops and locks the
    // Activity while its trusted document picker owns the screen.
    val savePicker = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
        recoveryDocuments.received(RecoveryPicker.CREATE_BACKUP, uri?.toString())
    }
    val openPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        recoveryDocuments.received(RecoveryPicker.OPEN_BACKUP, uri?.toString())
    }
    LaunchedEffect(documents.request?.id) {
        val request = documents.request ?: return@LaunchedEffect
        recoveryDocuments.markLaunched(request.id)
        try {
            when (request.kind) {
                RecoveryPicker.CREATE_BACKUP -> savePicker.launch(request.filename)
                RecoveryPicker.OPEN_BACKUP -> openPicker.launch(arrayOf("*/*"))
            }
        } catch (_: Exception) {
            recoveryDocuments.launchFailed(request.id)
        }
    }
    LaunchedEffect(documents.importDocument) {
        recoveryDocuments.consumeImportDocument()?.let(restore::selectDocument)
    }
    fun chooseImport() {
        restore.clear()
        authentication.lock()
        recoveryDocuments.requestImport()
    }
    if (documents.restoreOpen) {
        CompositionLocalProvider(LocalSaveableStateRegistry provides null) {
            BackupVerificationScreen(
                viewModel = restore,
                onChooseFile = ::chooseImport,
                onClose = {
                    restore.clear()
                    recoveryDocuments.closeRestore()
                    onRestoreClosed()
                },
            )
        }
        return
    }
    if (aboutOpen) {
        AboutScreen(onBack = { aboutOpen = false })
        return
    }
    BackHandler(enabled = state.screen == AuthenticationScreen.SETUP || state.screen == AuthenticationScreen.CHANGE_UNLOCK) {
        authentication.back()
    }
    BackHandler(enabled = state.isAuthenticating && state.screen == AuthenticationScreen.LOCKED) {
        authentication.lock()
    }

    // Public screens are outside the authenticated NavHost. A restored route is not authorization.
    when (state.screen) {
        AuthenticationScreen.WELCOME -> WelcomeScreen(onContinue = authentication::continueSetup, onVerifyBackup = ::chooseImport, pickerError = documents.pickerFailed, onAbout = { aboutOpen = true })
        AuthenticationScreen.SETUP, AuthenticationScreen.CHANGE_UNLOCK -> UnlockSetupScreen(
            selectedMethod = state.selectedMethod,
            onMethodSelected = authentication::selectMethod,
            onConfirm = { authentication.authenticate(authenticator) },
            errorMessage = state.errorMessage,
            isChanging = state.screen == AuthenticationScreen.CHANGE_UNLOCK,
            isAuthenticating = state.isAuthenticating,
        )
        AuthenticationScreen.LOCKED -> LockedScreen(
            preferredMethod = state.selectedMethod,
            errorMessage = if (documents.pickerFailed) "The Android file picker could not open. Try again after unlocking." else state.errorMessage,
            isAuthenticating = state.isAuthenticating || state.isErasing,
            infoMessage = when {
                state.isErasing -> "Erasing this phone's local vault. External backups are not affected."
                documents.exportDestination != null -> "Unlock again to encrypt and save your backup at the selected destination."
                else -> null
            },
            onUnlock = { authentication.authenticate(authenticator) },
            onAlternativeUnlock = {
                authentication.selectMethod(
                    if (state.selectedMethod == UnlockMethod.BIOMETRIC) UnlockMethod.DEVICE_CREDENTIAL
                    else UnlockMethod.BIOMETRIC,
                )
                authentication.authenticate(authenticator)
            },
        )
        AuthenticationScreen.RECOVERY_REQUIRED -> RecoveryRequiredScreen(onVerifyBackup = ::chooseImport, pickerError = documents.pickerFailed)
        AuthenticationScreen.UNLOCKED -> key(checkNotNull(state.navigationSession)) {
            // Fresh identity after every successful prompt; never restore an old graph across unlocks.
            val session = checkNotNull(authentication.activeSessionOrNull())
            val repository = remember(state.navigationSession) { application.createVaultRepository(session) }
            AuthenticatedNavigation(
                state = state,
                repository = repository,
                application = application,
                onLock = {
                    // Explicit user lock ends copy use. Background locking intentionally
                    // keeps the bounded clip available for pasting into another app.
                    application.sensitiveClipboard.clearIfOwned()
                    authentication.lock()
                },
                onChangeUnlock = authentication::changeUnlockMethod,
                onAutoLockTimeoutChanged = authentication::setAutoLockTimeout,
                sensitiveClipboard = application.sensitiveClipboard,
                backupDocumentWriter = application.backupDocumentWriter,
                recoveryDocuments = recoveryDocuments,
                onChooseDestination = {
                    recoveryDocuments.requestExport()
                    authentication.lock()
                },
                onEraseVault = { authentication.authenticateForErase(authenticator, application::eraseLocalVault) },
                onVerifyBackup = ::chooseImport,
                onAbout = { aboutOpen = true },
            )
        }
    }
}

@Composable
private fun AuthenticatedNavigation(
    state: AuthenticationUiState,
    repository: EncryptedVaultRepository,
    application: PasskeyCompassApplication,
    onLock: () -> Unit,
    onChangeUnlock: () -> Unit,
    onAutoLockTimeoutChanged: (com.passkeycompass.domain.AutoLockTimeout) -> Unit,
    sensitiveClipboard: SensitiveClipboard,
    backupDocumentWriter: com.passkeycompass.data.backup.BackupDocumentWriter,
    recoveryDocuments: RecoveryDocumentsViewModel,
    onChooseDestination: () -> Unit,
    onEraseVault: () -> Unit,
    onVerifyBackup: () -> Unit,
    onAbout: () -> Unit,
) {
    val sessionOwner = remember {
        object : ViewModelStoreOwner { override val viewModelStore = ViewModelStore() }
    }
    DisposableEffect(sessionOwner) {
        onDispose {
            sessionOwner.viewModelStore.clear()
        }
    }
    // Legacy Compose text fields can internally register saveable state. Block
    // registration for the entire sensitive graph, not just our own fields.
    CompositionLocalProvider(LocalSaveableStateRegistry provides null, LocalViewModelStoreOwner provides sessionOwner) {
        val navController = rememberNavController()
        val startRoute = remember {
            when {
                recoveryDocuments.state.value.exportDestination != null -> AppDestination.Recovery.route
                state.openSettings -> AppDestination.Settings.route
                else -> AppDestination.Vault.route
            }
        }
        fun navigateToTab(route: String) {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id)
                launchSingleTop = true
            }
        }
        val entry by navController.currentBackStackEntryAsState()
        val route = entry?.destination?.route ?: startRoute
        val title = when (route) {
            AppDestination.Recovery.route -> "Recovery"
            AppDestination.PracticeRecovery.route -> "Practice recovery"
            AppDestination.Passkeys.route -> "Passkeys"
            AppDestination.Settings.route -> "Settings"
            else -> "Passkey Compass"
        }
        // Keep the shell outside destination transitions: only screen content fades.
        CompassShell(
            title,
            if (route == AppDestination.PracticeRecovery.route) AppDestination.Recovery.route else route,
            ::navigateToTab,
        ) {
            NavHost(
                navController = navController,
                startDestination = startRoute,
            ) {
                composable(AppDestination.Vault.route) { backStackEntry ->
                    val vaultViewModel: VaultViewModel = viewModel(
                        viewModelStoreOwner = backStackEntry,
                        factory = VaultViewModel.Factory(repository),
                    )
                    val editorViewModel: VaultEditorViewModel = viewModel(
                        key = "vault-editor",
                        viewModelStoreOwner = backStackEntry,
                        factory = VaultEditorViewModel.Factory(repository),
                    )
                    // NavHost installs a child saveable registry for each entry.
                    // Mask it HERE as well as above the host so text fields cannot
                    // register credentials with that entry's saved-state holder.
                    CompositionLocalProvider(LocalSaveableStateRegistry provides null) {
                        VaultWorkspace(
                            vaultViewModel = vaultViewModel,
                            editorViewModel = editorViewModel,
                            onLock = onLock,
                            onCopyPassword = sensitiveClipboard::copyPassword,
                        )
                    }
                }
                composable(AppDestination.Recovery.route) { backStackEntry ->
                    val recoveryViewModel: RecoveryViewModel = viewModel(
                        viewModelStoreOwner = backStackEntry,
                        factory = RecoveryViewModel.Factory(PortableBackupService(repository), backupDocumentWriter, BackupRestoreService()),
                    )
                    LaunchedEffect(recoveryViewModel) {
                        recoveryDocuments.consumeExportDestination()?.let(recoveryViewModel::createKit)
                    }
                    CompositionLocalProvider(LocalSaveableStateRegistry provides null) {
                        RecoveryScreen(
                            viewModel = recoveryViewModel,
                            onChooseDestination = onChooseDestination,
                            onVerifyBackup = onVerifyBackup,
                            onCopyRecoveryKey = sensitiveClipboard::copyRecoveryKey,
                            onClearRecoveryKeyClipboard = sensitiveClipboard::clearIfOwned,
                            onPractice = { navController.navigate(AppDestination.PracticeRecovery.route) { launchSingleTop = true } },
                        )
                    }
                }
                composable(AppDestination.PracticeRecovery.route) { backStackEntry ->
                    val practice: PracticeRecoveryViewModel = viewModel(
                        viewModelStoreOwner = backStackEntry,
                        factory = PracticeRecoveryViewModel.Factory(),
                    )
                    CompositionLocalProvider(LocalSaveableStateRegistry provides null) {
                        PracticeRecoveryScreen(viewModel = practice, onBack = { navController.popBackStack() })
                    }
                }
                composable(AppDestination.Passkeys.route) {
                    PasskeysScreen()
                }
                composable(AppDestination.Settings.route) { backStackEntry ->
                    val maintenance: VaultMaintenanceViewModel = viewModel(
                        viewModelStoreOwner = backStackEntry,
                        factory = VaultMaintenanceViewModel.Factory(application.createVaultCleanup(repository)),
                    )
                    SettingsScreen(
                        preferredMethod = state.preferredMethod,
                        autoLockTimeout = state.autoLockTimeout,
                        onChangeUnlock = onChangeUnlock,
                        onAutoLockTimeoutChanged = onAutoLockTimeoutChanged,
                        onLock = onLock,
                        onEraseVault = onEraseVault,
                        isErasing = state.isErasing,
                        eraseErrorMessage = state.errorMessage,
                        maintenance = maintenance,
                        onOpenRecovery = { navigateToTab(AppDestination.Recovery.route) },
                        preferenceNotice = state.preferenceNotice,
                        onAbout = onAbout,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CompassShell(
    title: String,
    currentRoute: String,
    onTabSelected: (String) -> Unit,
    content: @Composable () -> Unit,
) {
    // Give editing its usable window above the IME. Fixed shell bars can otherwise
    // consume the entire viewport on a short landscape phone at large text sizes.
    val keyboardVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    Scaffold(
        modifier = Modifier.imePadding(),
        topBar = {
            if (!keyboardVisible) {
                TopAppBar(
                    title = { Text(title) },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                )
            }
        },
        bottomBar = {
            if (!keyboardVisible) CompassBottomBar(currentRoute, onTabSelected)
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)) { content() }
    }
}
