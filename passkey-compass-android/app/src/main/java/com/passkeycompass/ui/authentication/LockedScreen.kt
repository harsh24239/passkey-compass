package com.passkeycompass.ui.authentication

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material3.Badge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.passkeycompass.domain.UnlockMethod
import com.passkeycompass.ui.components.CompassIconTile
import com.passkeycompass.ui.components.CompassNote
import com.passkeycompass.ui.components.CompassPrimaryButton
import com.passkeycompass.ui.theme.CompassMuted

@Composable
fun LockedScreen(
    preferredMethod: UnlockMethod,
    errorMessage: String?,
    isAuthenticating: Boolean = false,
    onUnlock: () -> Unit,
    onAlternativeUnlock: () -> Unit,
    infoMessage: String? = null,
) {
    Column(
        modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().verticalScroll(rememberScrollState()).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        CompassIconTile(icon = Icons.Outlined.Lock, tileSize = 88.dp, iconSize = 44.dp, contentDescription = "Locked")
        Badge { Text("Locked") }
        Text("Vault locked", style = MaterialTheme.typography.displaySmall, modifier = Modifier.padding(top = 12.dp).semantics { heading() })
        Text("Unlock this phone to view your vault.", style = MaterialTheme.typography.bodyLarge, color = CompassMuted, modifier = Modifier.padding(top = 8.dp, bottom = 24.dp))
        if (errorMessage != null) {
            CompassNote(errorMessage, error = true, modifier = Modifier.padding(bottom = 16.dp))
        }
        if (infoMessage != null) CompassNote(infoMessage, modifier = Modifier.padding(bottom = 16.dp))
        CompassPrimaryButton(
            text = if (preferredMethod == UnlockMethod.BIOMETRIC) "Unlock with fingerprint or face" else "Unlock with screen lock",
            icon = if (preferredMethod == UnlockMethod.BIOMETRIC) Icons.Outlined.Fingerprint else Icons.Outlined.PhoneAndroid,
            modifier = Modifier.fillMaxWidth(),
            enabled = !isAuthenticating,
            onClick = onUnlock,
        )
        TextButton(
            onClick = onAlternativeUnlock,
            enabled = !isAuthenticating,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        ) {
            Text(if (preferredMethod == UnlockMethod.BIOMETRIC) "Use phone screen lock instead" else "Use fingerprint or face instead")
        }
        Text(
            "Phone unlock protects this device. Cross-device recovery uses your encrypted backup and separate recovery key.",
            style = MaterialTheme.typography.bodyMedium,
            color = CompassMuted,
            modifier = Modifier.padding(top = 20.dp),
        )
    }
}
