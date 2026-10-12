package com.passkeycompass.ui.recovery

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.passkeycompass.ui.components.CompassCard
import com.passkeycompass.ui.components.CompassIconTile
import com.passkeycompass.ui.components.CompassNote
import com.passkeycompass.ui.components.CompassOutlineButton
import com.passkeycompass.ui.components.CompassPrimaryButton
import com.passkeycompass.ui.components.RadioOption
import com.passkeycompass.domain.UnlockMethod
import com.passkeycompass.ui.theme.CompassBackground
import com.passkeycompass.ui.theme.CompassMuted

@Composable
fun BackupVerificationScreen(viewModel: RestoreViewModel, onChooseFile: () -> Unit, onClose: () -> Unit) {
    val state by viewModel.state.collectAsState()
    BackHandler(onBack = onClose)
    Scaffold(containerColor = CompassBackground) { insets ->
        Column(
            Modifier.fillMaxSize().padding(insets).imePadding().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            CompassIconTile(Icons.Outlined.Key, large = true)
            Text(if (state.step == RestoreStep.RESTORED) "Vault restored" else "Verify and restore", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { heading() })
            Text("Backup file + recovery key", style = MaterialTheme.typography.bodyLarge, color = CompassMuted)
            when (state.step) {
                RestoreStep.SELECT_FILE -> {
                    Text("Choose your Passkey Compass backup file. You'll need its recovery key, not your phone's PIN or password.", style = MaterialTheme.typography.bodyLarge, color = CompassMuted)
                    CompassPrimaryButton("Choose backup file", modifier = Modifier.fillMaxWidth(), onClick = onChooseFile)
                }
                RestoreStep.READING -> CompassNote("Reading your backup file. Your accounts are still encrypted.")
                RestoreStep.ENTER_KEY -> {
                    Text("Enter your separately stored recovery key", style = MaterialTheme.typography.titleLarge)
                    OutlinedTextField(
                        value = state.enteredKey, onValueChange = viewModel::setKey,
                        label = { Text("Recovery key") }, modifier = Modifier.fillMaxWidth(),
                        singleLine = true, visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, keyboardType = KeyboardType.Password),
                        supportingText = { Text("11 groups of 5 characters; hyphens and spaces are accepted") },
                    )
                    CompassPrimaryButton("Verify backup", modifier = Modifier.fillMaxWidth(), enabled = state.enteredKey.isNotBlank(), onClick = viewModel::verify)
                    CompassOutlineButton("Choose another file", modifier = Modifier.fillMaxWidth(), onClick = onChooseFile)
                }
                RestoreStep.VERIFYING -> CompassNote("Checking your key and the complete backup before showing a preview.")
                RestoreStep.VERIFIED -> {
                    val preview = checkNotNull(state.preview)
                    CompassNote("The complete backup contains ${preview.accountCount} verified ${if (preview.accountCount == 1) "account" else "accounts"}.", title = "Backup authenticated", icon = Icons.Outlined.Check)
                    if (preview.titles.isNotEmpty()) {
                        CompassCard(modifier = Modifier.fillMaxWidth()) {
                            Text("Account summary", style = MaterialTheme.typography.titleLarge)
                            preview.titles.forEach { title ->
                                Text(title, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 8.dp))
                            }
                            if (preview.accountCount > preview.titles.size) {
                                Text("And ${preview.accountCount - preview.titles.size} more accounts", color = CompassMuted, modifier = Modifier.padding(top = 8.dp))
                            }
                        }
                    }
                    CompassNote("This preview lets you review the backup. Your accounts haven't been restored or replaced yet.", title = "This phone's vault has not changed")
                    if (viewModel.canRestore) {
                        CompassPrimaryButton("Restore accounts on this phone", modifier = Modifier.fillMaxWidth(), onClick = viewModel::beginRestore)
                    }
                    CompassPrimaryButton("Done", modifier = Modifier.fillMaxWidth(), onClick = onClose)
                }
                RestoreStep.CONFIRM_RESTORE -> {
                    Text("Set up the restored vault", style = MaterialTheme.typography.titleLarge)
                    CompassNote("We'll create an encrypted vault protected by this phone's authentication. The backup's accounts won't be merged with existing accounts. Any previous vault copy is kept until you remove it in Settings.")
                    RadioOption("Phone screen lock", "Use this phone's PIN, pattern, or password", state.selectedMethod == UnlockMethod.DEVICE_CREDENTIAL, Icons.Outlined.Lock, { viewModel.selectUnlockMethod(UnlockMethod.DEVICE_CREDENTIAL) })
                    RadioOption("Strong biometric", "Use an enrolled strong biometric on this phone", state.selectedMethod == UnlockMethod.BIOMETRIC, Icons.Outlined.Fingerprint, { viewModel.selectUnlockMethod(UnlockMethod.BIOMETRIC) })
                    CompassNote("This choice sets your first unlock prompt. Both a supported fingerprint or face unlock and your phone's screen lock can still open the restored vault.")
                    if (state.requiresReplacement) {
                        CompassNote("A vault or unlock setup already exists on this phone. Restoring will use the backup's accounts instead. Kept vault copies are not recovery backups and won't be restored automatically.", title = "Replace this phone's active vault", warning = true)
                        Row(modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).toggleable(state.replacementConfirmed, role = Role.Checkbox, onValueChange = viewModel::confirmReplacement), verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = state.replacementConfirmed, onCheckedChange = null)
                            Text("I understand and want to replace the active vault", modifier = Modifier.weight(1f))
                        }
                    }
                    OutlinedTextField(
                        value = state.enteredKey, onValueChange = viewModel::setKey,
                        label = { Text("Enter the recovery key again") }, modifier = Modifier.fillMaxWidth(),
                        singleLine = true, visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, keyboardType = KeyboardType.Password),
                        supportingText = { Text("The preview did not retain your recovery key") },
                    )
                    CompassPrimaryButton(
                        if (state.requiresReplacement) "Authorize replacement and restore" else "Authorize and restore",
                        modifier = Modifier.fillMaxWidth(),
                        enabled = state.enteredKey.isNotBlank() && (!state.requiresReplacement || state.replacementConfirmed),
                        onClick = viewModel::restoreVault,
                    )
                }
                RestoreStep.PREPARING_RESTORE -> CompassNote("Checking the complete backup again. Your current vault hasn't been replaced yet.")
                RestoreStep.AUTHORIZING_RESTORE -> CompassNote("Confirm with this phone's authentication. We'll prepare and check the restored vault before making it active. Once the switch has started, it may finish even if you leave the app.")
                RestoreStep.RESTORED -> {
                    CompassNote("Restored ${state.restoredAccountCount} ${if (state.restoredAccountCount == 1) "account" else "accounts"} to a new vault on this phone. Any previous vault copy was kept.", title = "Restore activated", icon = Icons.Outlined.Check)
                    Text("Unlock the restored vault with this phone's authentication. Keep your backup file and recovery key separately.", style = MaterialTheme.typography.bodyLarge, color = CompassMuted)
                    CompassPrimaryButton("Go to unlock", modifier = Modifier.fillMaxWidth(), onClick = onClose)
                }
                RestoreStep.ERROR -> {
                    CompassNote(checkNotNull(state.problem).message(), title = "Verification or restore did not complete", error = true)
                    if (state.hasSelectedFile && state.problem in setOf(RestoreProblem.INVALID_KEY_ENCODING, RestoreProblem.KEY_OR_FILE_MISMATCH)) {
                        CompassPrimaryButton("Enter the key again", modifier = Modifier.fillMaxWidth(), onClick = viewModel::retryKey)
                    }
                    if (state.hasSelectedFile && state.problem in setOf(RestoreProblem.DEVICE_AUTHENTICATION, RestoreProblem.TARGET_CHANGED, RestoreProblem.RESTORE_STORAGE)) {
                        CompassPrimaryButton("Verify this backup again", modifier = Modifier.fillMaxWidth(), onClick = viewModel::retryKey)
                    }
                    CompassOutlineButton("Choose another file", modifier = Modifier.fillMaxWidth(), onClick = onChooseFile)
                }
            }
            if (state.step !in setOf(RestoreStep.VERIFIED, RestoreStep.RESTORED)) CompassOutlineButton("Cancel", modifier = Modifier.fillMaxWidth(), onClick = onClose)
            Text("Keep your backup file and recovery key separate. Passkey Compass cannot reset your key or recover your vault for you.", style = MaterialTheme.typography.bodyLarge, color = CompassMuted)
        }
    }
}

private fun RestoreProblem.message(): String = when (this) {
    RestoreProblem.CANNOT_READ -> "We couldn't read this file from your selected storage. Check access or choose another copy."
    RestoreProblem.TOO_LARGE -> "This file is larger than the supported backup size. Choose a Passkey Compass backup file."
    RestoreProblem.INVALID_FILE -> "This is not a complete Passkey Compass backup. It may be invalid, truncated, or contain extra data."
    RestoreProblem.UNSUPPORTED_VERSION -> "This backup version is not supported by this app build. Keep the file and use a compatible version."
    RestoreProblem.UNSUPPORTED_SUITE -> "This app can't read the backup's encryption format. Keep the file and use a compatible version of Passkey Compass."
    RestoreProblem.INVALID_KEY_ENCODING -> "Check your recorded key: it needs all 11 groups of 5 characters. The length, characters, or checksum do not match the key format."
    RestoreProblem.KEY_OR_FILE_MISMATCH -> "The recovery key may not match this backup, or the file may be damaged or modified. Check the key or try another saved copy."
    RestoreProblem.INVALID_ACCOUNT_DATA -> "Your key opened the backup, but its account data couldn't be read safely. The accounts won't be previewed or restored."
    RestoreProblem.VERIFICATION_FAILED -> "The backup could not be verified. No vault data has changed."
    RestoreProblem.DEVICE_AUTHENTICATION -> "This phone couldn't authorize the restored vault. Existing vault copies were kept. Verify the backup again to retry."
    RestoreProblem.TARGET_CHANGED -> "The active vault changed during restore. Verify the backup again and confirm which vault to replace."
    RestoreProblem.RESTORE_STORAGE -> "We couldn't finish saving or activating the restored vault. Existing files were kept. Check available storage and verify the backup again before retrying."
    RestoreProblem.ACTIVATION_UNCERTAIN -> "We couldn't confirm whether restore finished. The restored vault may already be active. Available vault copies and keys were kept. Restart the app and try unlocking before starting another restore."
}
