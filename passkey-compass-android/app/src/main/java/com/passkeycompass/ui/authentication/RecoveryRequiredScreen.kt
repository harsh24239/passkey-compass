package com.passkeycompass.ui.authentication

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.passkeycompass.ui.components.CompassIconTile
import com.passkeycompass.ui.components.CompassNote
import com.passkeycompass.ui.components.CompassOutlineButton
import com.passkeycompass.ui.theme.CompassMuted

@Composable
fun RecoveryRequiredScreen(onVerifyBackup: () -> Unit, pickerError: Boolean = false) {
    Column(
        modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        CompassIconTile(icon = Icons.Outlined.ErrorOutline, large = true)
        Text("This phone needs recovery.", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { heading() })
        Text(
            "The device unlock key is unavailable. Passkey Compass will not create an empty replacement vault.",
            style = MaterialTheme.typography.bodyLarge,
            color = CompassMuted,
        )
        CompassNote(
            title = "Verify your backup and key",
            text = "Choose the encrypted backup and your separate recovery key. Verify the full backup before authorizing a new vault.",
            warning = true,
            icon = Icons.Outlined.Key,
        )
        if (pickerError) CompassNote("The Android file picker could not open. Try choosing the backup again.", error = true)
        CompassOutlineButton("Verify a backup", modifier = Modifier.fillMaxWidth(), onClick = onVerifyBackup)
        Text(
            "This fail-closed state protects against silently replacing a vault after key invalidation.",
            style = MaterialTheme.typography.bodyMedium,
            color = CompassMuted,
        )
    }
}
