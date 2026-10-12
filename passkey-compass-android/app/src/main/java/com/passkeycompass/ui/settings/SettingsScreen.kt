package com.passkeycompass.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.TextButton
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import com.passkeycompass.domain.AutoLockTimeout
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.unit.dp
import com.passkeycompass.domain.UnlockMethod
import com.passkeycompass.ui.components.CompassCard
import com.passkeycompass.ui.components.CompassIconTile
import com.passkeycompass.ui.components.CompassNote
import com.passkeycompass.ui.components.CompassOutlineButton
import com.passkeycompass.ui.components.CompassPrimaryButton
import com.passkeycompass.ui.components.CompassDangerButton
import com.passkeycompass.ui.theme.CompassMuted

@Composable
fun SettingsScreen(
    preferredMethod: UnlockMethod,
    autoLockTimeout: AutoLockTimeout,
    onChangeUnlock: () -> Unit,
    onAutoLockTimeoutChanged: (AutoLockTimeout) -> Unit,
    onLock: () -> Unit,
    onEraseVault: () -> Unit,
    isErasing: Boolean = false,
    eraseErrorMessage: String? = null,
    maintenance: VaultMaintenanceViewModel,
    onOpenRecovery: () -> Unit,
    preferenceNotice: String? = null,
    onAbout: (() -> Unit)? = null,
) {
    val storage by maintenance.state.collectAsState()
    DisposableEffect(maintenance) { onDispose { maintenance.clear() } }
    var autoLockMenuExpanded by remember { mutableStateOf(false) }
    var eraseDialogOpen by remember { mutableStateOf(false) }
    var eraseConfirmed by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { heading() })
        Text("Manage unlocking on this phone.", style = MaterialTheme.typography.bodyLarge, color = CompassMuted)
        CompassCard {
            CompassIconTile(icon = if (preferredMethod == UnlockMethod.BIOMETRIC) Icons.Outlined.Fingerprint else Icons.Outlined.Lock)
            Text("Preferred unlock", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 12.dp))
            Text(
                if (preferredMethod == UnlockMethod.BIOMETRIC) "Fingerprint or face" else "Phone screen lock",
                style = MaterialTheme.typography.bodyLarge,
                color = CompassMuted,
                modifier = Modifier.padding(top = 4.dp),
            )
            Text("Used to unlock this phone's vault. Recovery remains separate.", style = MaterialTheme.typography.bodyMedium, color = CompassMuted, modifier = Modifier.padding(top = 8.dp))
            preferenceNotice?.let { CompassNote(it, warning = true, modifier = Modifier.padding(top = 8.dp)) }
            CompassOutlineButton("Change preferred unlock", modifier = Modifier.fillMaxWidth().padding(top = 8.dp), onClick = onChangeUnlock)
        }
        CompassCard {
            Text("Auto-lock", style = MaterialTheme.typography.titleMedium)
            Text(
                "Locks after inactivity. Leaving the app locks immediately.",
                style = MaterialTheme.typography.bodyMedium,
                color = CompassMuted,
                modifier = Modifier.padding(top = 6.dp),
            )
            Box(Modifier.fillMaxWidth().padding(top = 8.dp)) {
                CompassOutlineButton(
                    text = autoLockTimeout.label,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { autoLockMenuExpanded = true },
                )
                DropdownMenu(
                    expanded = autoLockMenuExpanded,
                    onDismissRequest = { autoLockMenuExpanded = false },
                ) {
                    AutoLockTimeout.entries.forEach { timeout ->
                        DropdownMenuItem(
                            text = { Text(timeout.label) },
                            onClick = {
                                autoLockMenuExpanded = false
                                onAutoLockTimeoutChanged(timeout)
                            },
                        )
                    }
                }
            }
        }
        CompassCard {
            Text("Retained vault storage", style = MaterialTheme.typography.titleMedium)
            Text("Remove inactive restore copies and unused device keys. The active vault stays protected.", color = CompassMuted, modifier = Modifier.padding(top = 8.dp))
            if (storage.busy) Text("Checking or removing retained storage…", modifier = Modifier.padding(top = 8.dp))
            else CompassOutlineButton("Review retained storage", modifier = Modifier.fillMaxWidth().padding(top = 8.dp), onClick = maintenance::review)
            storage.message?.let { CompassNote(it, warning = true, modifier = Modifier.padding(top = 8.dp)) }
            storage.result?.let { result -> CompassNote("Removed ${result.removedGroups} inactive groups and ${result.removedKeys} unused keys. ${result.failedGroups} groups could not be fully removed; review again to retry. The active vault was preserved.", modifier = Modifier.padding(top = 8.dp), warning = result.failedGroups > 0) }
            CompassOutlineButton("Open Recovery", modifier = Modifier.fillMaxWidth().padding(top = 8.dp), onClick = onOpenRecovery)
        }
        CompassCard {
            CompassIconTile(Icons.Outlined.Delete)
            Text("Erase this vault", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 12.dp))
            Text("Remove the local vault and device keys from this phone. External backup files are not deleted.", color = CompassMuted, modifier = Modifier.padding(top = 6.dp))
            eraseErrorMessage?.let { CompassNote(it, error = true, modifier = Modifier.padding(top = 8.dp)) }
            CompassDangerButton(
                if (isErasing) "Erasing local vault…" else "Erase local vault",
                enabled = !isErasing,
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                onClick = {
                    eraseConfirmed = false
                    eraseDialogOpen = true
                },
            )
        }
        CompassPrimaryButton("Lock vault", icon = Icons.Outlined.Lock, modifier = Modifier.fillMaxWidth(), onClick = onLock)
        CompassNote(
            title = "Recovery remains separate",
            text = "Phone unlock protects this device. Recovery needs both the backup file and separate key.",
            icon = Icons.Outlined.Settings,
        )
        onAbout?.let { CompassOutlineButton("Privacy and open-source notices", modifier = Modifier.fillMaxWidth(), onClick = it) }
    }
    storage.plan?.let { plan ->
        AlertDialog(
            onDismissRequest = maintenance::clear,
            title = { Text("Remove inactive vault copies?") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("${plan.oldVaultCopies} inactive copies, ${plan.obsoleteKeys} unused keys, and ${plan.temporaryFiles} selector temporary files can be removed. ${plan.preservedItems} unknown or protected items will be kept.")
                    Text("Removal is permanent. It does not erase external backups or guarantee physical flash erasure. The current vault and its key are preserved. A started removal group may finish if you leave the app.")
                    if (plan.hasRemovableItems) Row(modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).toggleable(storage.confirmed, role = Role.Checkbox, onValueChange = maintenance::confirm), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = storage.confirmed, onCheckedChange = null)
                        Text("Remove these inactive copies and unused keys", modifier = Modifier.weight(1f))
                    }
                }
            },
            confirmButton = { TextButton(onClick = maintenance::remove, enabled = storage.confirmed && plan.hasRemovableItems) { Text("Remove inactive storage") } },
            dismissButton = { TextButton(onClick = maintenance::clear) { Text("Keep storage") } },
        )
    }
    if (eraseDialogOpen) {
        AlertDialog(
            onDismissRequest = { eraseDialogOpen = false },
            title = { Text("Erase local vault?") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("This permanently removes the vault, retained local copies, device keys and unlock settings from this phone.")
                    Text("External .pcbak backups and recovery keys stored elsewhere are not deleted. Android cannot guarantee physical flash erasure.", color = CompassMuted)
                    Row(
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).toggleable(eraseConfirmed, role = Role.Checkbox) { eraseConfirmed = it },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(checked = eraseConfirmed, onCheckedChange = null)
                        Text("I understand this cannot be undone", modifier = Modifier.weight(1f))
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        eraseDialogOpen = false
                        onEraseVault()
                    },
                    enabled = eraseConfirmed,
                ) { Text("Continue") }
            },
            dismissButton = { TextButton(onClick = { eraseDialogOpen = false }) { Text("Cancel") } },
        )
    }
}
