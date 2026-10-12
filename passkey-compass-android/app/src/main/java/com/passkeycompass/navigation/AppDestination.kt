package com.passkeycompass.navigation

sealed class AppDestination(val route: String) {
    data object Welcome : AppDestination("welcome")
    data object UnlockSetup : AppDestination("unlock-setup")
    data object Locked : AppDestination("locked")
    data object Vault : AppDestination("vault")
    data object Recovery : AppDestination("recovery")
    data object PracticeRecovery : AppDestination("practice-recovery")
    data object Passkeys : AppDestination("passkeys")
    data object Settings : AppDestination("settings")
    data object RecoveryRequired : AppDestination("recovery-required")
}
