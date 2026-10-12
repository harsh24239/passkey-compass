package com.passkeycompass.ui.recovery

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.imePadding
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.Usb
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.passkeycompass.ui.components.CompassCard
import com.passkeycompass.ui.components.CompassIconTile
import com.passkeycompass.ui.components.CompassNote
import com.passkeycompass.ui.components.CompassOutlineButton
import com.passkeycompass.ui.components.CompassPrimaryButton
import com.passkeycompass.ui.components.CompassTextButton
import com.passkeycompass.ui.theme.CompassMuted
import com.passkeycompass.data.backup.RecoveryCoverage
import java.text.DateFormat
import java.util.Date

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun RecoveryScreen(
    viewModel: RecoveryViewModel,
    onChooseDestination: () -> Unit,
    onVerifyBackup: () -> Unit,
    onCopyRecoveryKey: (String) -> Boolean,
    onClearRecoveryKeyClipboard: () -> Boolean,
    onPractice: () -> Unit,
) {
    val state by viewModel.state.collectAsState()
    var displayedKey by remember { mutableStateOf<String?>(null) }
    var keyCopied by remember { mutableStateOf(false) }
    var keyCopyFailed by remember { mutableStateOf(false) }
    var keyClipboardCleared by remember { mutableStateOf(false) }
    var keyClearFailed by remember { mutableStateOf(false) }
    var destinationPanelOpen by remember { mutableStateOf(false) }
    LaunchedEffect(state.step) {
        keyCopied = false
        keyCopyFailed = false
        keyClipboardCleared = false
        keyClearFailed = false
        displayedKey = if (state.step == RecoveryStep.SHOW_KEY) viewModel.consumeRecoveryKeyDisplay() else null
    }
    DisposableEffect(viewModel) { onDispose { viewModel.clear() } }
    LaunchedEffect(viewModel) { viewModel.refreshReadiness() }

    if (destinationPanelOpen) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { destinationPanelOpen = false },
            sheetState = sheetState,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().imePadding().verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Choose a backup location", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "The next screen is Android's document picker. Choose the place where you want to save the encrypted backup file; Passkey Compass never signs in to or syncs with a storage provider.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = CompassMuted,
                )
                DestinationOption(Icons.Outlined.FolderOpen, "This device", "Save in Downloads or another folder on this phone.")
                DestinationOption(Icons.Outlined.Cloud, "Cloud storage", "Choose Google Drive, OneDrive, or another installed provider from the picker menu.")
                DestinationOption(Icons.Outlined.Usb, "USB or another location", "Connect the device first, then select the USB drive or document provider in the picker.")
                CompassNote(
                    "If Android opens phone storage first, that is only the picker's last location. Open its side panel or menu to switch providers. Only the encrypted .pcbak file is written.",
                    modifier = Modifier.padding(top = 4.dp),
                )
                CompassPrimaryButton(
                    "Open Android picker",
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    onClick = {
                        destinationPanelOpen = false
                        onChooseDestination()
                    },
                )
                CompassOutlineButton(
                    "Not now",
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { destinationPanelOpen = false },
                )
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        CompassIconTile(Icons.Outlined.Shield, large = true, contentDescription = "Recovery")
        Text("Recovery", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { heading() })
        Text("Keep the encrypted backup and recovery key separate.", style = MaterialTheme.typography.bodyLarge, color = CompassMuted)
        CompassCard {
            Text(when (state.readiness.coverage) {
                RecoveryCoverage.CURRENT -> "Latest checked kit covers this vault"
                RecoveryCoverage.STALE -> "Your checked kit needs an update"
                RecoveryCoverage.NOT_CHECKED -> "No checked kit recorded for this vault"
                RecoveryCoverage.UNAVAILABLE -> "Recovery check record unavailable"
            }, style = MaterialTheme.typography.titleMedium)
            Text(when (state.readiness.coverage) {
                RecoveryCoverage.CURRENT -> "This kit includes your latest saved accounts. Keep its file and key separate. Check that you can still access the file; this check does not confirm a cloud upload."
                RecoveryCoverage.STALE -> "Your accounts changed since this kit was checked. Make a new kit to include the changes. Each older backup still needs its original key."
                RecoveryCoverage.NOT_CHECKED -> "Make a recovery kit and confirm its key. After restoring a vault, make a new kit for this phone."
                RecoveryCoverage.UNAVAILABLE -> "We couldn't read this phone's kit check record. Make and confirm a new kit to check your recovery setup again."
            }, color = CompassMuted, modifier = Modifier.padding(top = 8.dp))
            state.readiness.checkedAtMillis?.let { Text("Kit ${state.readiness.kitNumber} checked ${DateFormat.getDateTimeInstance().format(Date(it))}", color = CompassMuted, modifier = Modifier.padding(top = 8.dp)) }
            state.readiness.epoch?.let { Text("Kit ID ${it.take(8)} — not your recovery key", color = CompassMuted) }
        }
        when (state.step) {
            RecoveryStep.IDLE -> {
                if (state.creationCancelled) {
                    CompassNote(
                        "Backup creation cancelled. An incomplete encrypted file may remain at the selected location. Delete that file before trying again.",
                        warning = true,
                    )
                }
                CompassCard {
                    Text(if (state.readiness.coverage == RecoveryCoverage.STALE) "Update your recovery kit" else "Make a recovery kit", style = MaterialTheme.typography.titleLarge)
                    Text("Save an encrypted backup, then unlock again. A new recovery key appears once; keep it separate.", style = MaterialTheme.typography.bodyLarge, color = CompassMuted, modifier = Modifier.padding(top = 8.dp))
                    Text("Choose phone storage, cloud, USB, or another provider in Android's picker. Only encrypted backup bytes leave the app.", style = MaterialTheme.typography.bodyMedium, color = CompassMuted, modifier = Modifier.padding(top = 8.dp))
                    CompassPrimaryButton(if (state.readiness.coverage == RecoveryCoverage.STALE) "Make an updated kit" else "Make a new recovery kit", modifier = Modifier.fillMaxWidth().padding(top = 16.dp), onClick = { destinationPanelOpen = true })
                }
                CompassOutlineButton("Verify a backup", modifier = Modifier.fillMaxWidth(), onClick = onVerifyBackup)
                CompassCard {
                    Text("Practice with a sample", style = MaterialTheme.typography.titleMedium)
                    Text("Learn how a backup file and key work together using two fake accounts. This does not test or change your own recovery kit.", style = MaterialTheme.typography.bodyLarge, color = CompassMuted, modifier = Modifier.padding(top = 8.dp))
                    CompassOutlineButton("Try sample recovery", icon = Icons.AutoMirrored.Outlined.MenuBook, modifier = Modifier.fillMaxWidth().padding(top = 12.dp), onClick = onPractice)
                }
            }
            RecoveryStep.PREPARING -> {
                CompassNote("Saving your encrypted backup and checking the saved file. Keep the app open until your recovery key appears.")
                CompassOutlineButton(
                    "Cancel backup creation",
                    modifier = Modifier.fillMaxWidth(),
                    onClick = viewModel::cancelKitCreation,
                )
            }
            RecoveryStep.SHOW_KEY -> {
                if (displayedKey != null) {
                    CompassCard {
                        Text("Store your recovery key separately", style = MaterialTheme.typography.titleLarge)
                        Text("Write this key down or store it separately from your backup file. Save it now: you won't be able to view it again after leaving this step.", style = MaterialTheme.typography.bodyLarge, color = CompassMuted, modifier = Modifier.padding(top = 8.dp))
                        Text(checkNotNull(displayedKey), style = MaterialTheme.typography.bodyLarge, fontFamily = FontFamily.Monospace, modifier = Modifier.padding(top = 20.dp))
                        CompassOutlineButton(
                            when {
                                keyCopied -> "Copy recovery key again"
                                keyCopyFailed -> "Copy failed — try again"
                                else -> "Copy recovery key"
                            },
                            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                            onClick = {
                                keyCopied = onCopyRecoveryKey(checkNotNull(displayedKey))
                                keyCopyFailed = !keyCopied
                                 keyClipboardCleared = false
                                 keyClearFailed = false
                            },
                        )
                        if (keyCopied) {
                            CompassNote(
                                "The key is ready to paste into a secure note or another app. Paste it within about 5 minutes; Android and Passkey Compass treat it as sensitive clipboard content.",
                                modifier = Modifier.padding(top = 12.dp),
                            )
                            CompassTextButton(
                                "Clear copied key now",
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                     keyClipboardCleared = onClearRecoveryKeyClipboard()
                                     keyClearFailed = !keyClipboardCleared
                                     if (keyClipboardCleared) keyCopied = false
                                },
                            )
                        }
                        if (keyCopyFailed) {
                            CompassNote(
                                "Android did not confirm the clipboard write. Try the button again or use the displayed key manually.",
                                warning = true,
                                modifier = Modifier.padding(top = 12.dp),
                            )
                        }
                         if (keyClearFailed) {
                             CompassNote(
                                 "Android did not confirm clearing the copied key. Try clearing again.",
                                 warning = true,
                                 modifier = Modifier.padding(top = 12.dp),
                             )
                         }
                         if (keyClipboardCleared) {
                            CompassNote(
                                 "The app-owned clipboard entry is no longer present. Clipboard history or copies in other apps are not removed.",
                                modifier = Modifier.padding(top = 12.dp),
                            )
                        }
                        CompassNote(
                            "Copying can expose the key to clipboard history or sync. Android marks it sensitive, and Passkey Compass clears its owned clipboard entry after about 5 minutes when possible.",
                            warning = true,
                            modifier = Modifier.padding(top = 12.dp),
                        )
                        CompassPrimaryButton("I've stored my recovery key", modifier = Modifier.fillMaxWidth().padding(top = 20.dp), onClick = {
                            displayedKey = null
                            keyCopied = false
                            keyCopyFailed = false
                            viewModel.confirmRecoveryKeySaved()
                        })
                    }
                } else {
                    CompassNote("Didn't save the key? Make a new recovery kit. Passkey Compass cannot recover the previous key.", warning = true)
                    CompassPrimaryButton("Make a new kit", onClick = { destinationPanelOpen = true })
                }
            }
            RecoveryStep.CONFIRM_KEY -> {
                Text("Confirm your recovery key", style = MaterialTheme.typography.titleLarge)
                Text("Enter the key you just saved. We'll use it to open and check this backup. Passkey Compass does not save your recovery key.", style = MaterialTheme.typography.bodyLarge, color = CompassMuted)
                OutlinedTextField(
                    value = state.enteredRecoveryKey, onValueChange = viewModel::setEnteredRecoveryKey,
                    modifier = Modifier.fillMaxWidth(), enabled = !state.isBusy,
                    label = { Text("Recovery key") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, keyboardType = KeyboardType.Password),
                    visualTransformation = PasswordVisualTransformation(),
                    supportingText = { Text("Hyphens and spaces are accepted") },
                )
                state.errorMessage?.let { CompassNote(it, error = true) }
                CompassPrimaryButton(if (state.isBusy) "Checking…" else "Confirm recovery key", modifier = Modifier.fillMaxWidth(), enabled = !state.isBusy && state.enteredRecoveryKey.isNotBlank(), onClick = viewModel::confirmRecoveryKey)
            }
            RecoveryStep.COMPLETE -> {
                CompassNote("Your saved file opened with your recovery key. Keep them in separate places. If you chose cloud storage, check that the upload has finished.", title = "Recovery kit checked", icon = Icons.Outlined.Check)
                if (state.metadataWarning) CompassNote("Your backup opened, but we couldn't save its check record on this phone. Keep the file and key. Check this record again or make a new kit before relying on the status shown here.", warning = true)
                CompassOutlineButton("Verify a saved backup", modifier = Modifier.fillMaxWidth(), onClick = onVerifyBackup)
                 CompassPrimaryButton("Make another recovery kit", modifier = Modifier.fillMaxWidth(), onClick = { destinationPanelOpen = true })
            }
            RecoveryStep.ERROR -> {
                CompassNote(checkNotNull(state.errorMessage), title = "Recovery kit did not complete", warning = true)
                 CompassPrimaryButton("Choose a new file", onClick = { destinationPanelOpen = true })
            }
        }
        if (state.step != RecoveryStep.IDLE && !state.isBusy) {
            CompassOutlineButton("Back to Recovery", modifier = Modifier.fillMaxWidth(), onClick = viewModel::clear)
        }
        CompassNote("Phone unlock protects this device. Recovery needs the backup file and separate key; replacing a vault always requires confirmation.")
    }
}

@Composable
private fun DestinationOption(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, description: String) {
    CompassCard(modifier = Modifier.fillMaxWidth()) {
        androidx.compose.foundation.layout.Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
        ) {
            CompassIconTile(icon)
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(description, style = MaterialTheme.typography.bodyMedium, color = CompassMuted, modifier = Modifier.padding(top = 4.dp))
            }
        }
    }
}
