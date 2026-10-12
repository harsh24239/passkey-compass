package com.passkeycompass.domain

sealed interface VaultAccessState {
    data object NotConfigured : VaultAccessState
    data object Locked : VaultAccessState
    data object Unlocked : VaultAccessState
    data object RecoveryRequired : VaultAccessState
}
