package com.passkeycompass.ui.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.passkeycompass.R
import com.passkeycompass.ui.components.CompassNote
import com.passkeycompass.ui.components.CompassPrimaryButton
import com.passkeycompass.ui.components.CompassOutlineButton
import com.passkeycompass.ui.theme.CompassMuted
import com.passkeycompass.ui.theme.CompassPrimary
import com.passkeycompass.ui.theme.CompassSecondary

@Composable
fun WelcomeScreen(onContinue: () -> Unit, onVerifyBackup: () -> Unit, pickerError: Boolean = false, onAbout: (() -> Unit)? = null) {
    Column(
        modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Column {
            Image(
                painter = painterResource(R.drawable.passkey_compass_logo),
                contentDescription = "Passkey Compass logo",
                modifier = Modifier.size(64.dp),
                contentScale = ContentScale.Crop,
            )
            Spacer(Modifier.size(20.dp))
            Text("Private vault. On your phone.", style = androidx.compose.material3.MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { heading() })
            Spacer(Modifier.size(8.dp))
            Text("No app account. No automatic cloud sync.", style = androidx.compose.material3.MaterialTheme.typography.bodyLarge, color = CompassMuted)
            Spacer(Modifier.size(20.dp))
            val fontScale = LocalDensity.current.fontScale
            BoxWithConstraints {
                if (maxWidth >= 480.dp && fontScale < 1.5f) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        WelcomeCard(Icons.Outlined.Fingerprint, "Unlock", "this phone", "Use this phone's biometric or screen lock.", Modifier.weight(1f))
                        WelcomeCard(Icons.Outlined.Key, "Recover", "another phone", "Use an encrypted backup and separate recovery key.", Modifier.weight(1f))
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        WelcomeCard(Icons.Outlined.Fingerprint, "Unlock", "this phone", "Use this phone's biometric or screen lock.", Modifier.fillMaxWidth())
                        WelcomeCard(Icons.Outlined.Key, "Recover", "another phone", "Use an encrypted backup and separate recovery key.", Modifier.fillMaxWidth())
                    }
                }
            }
            Spacer(Modifier.size(20.dp))
            CompassNote("Keep the backup file and recovery key separate. There is no reset service.")
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (pickerError) CompassNote("The Android file picker could not open. Try choosing the backup again.", error = true)
            CompassOutlineButton("Verify an existing backup", modifier = Modifier.fillMaxWidth(), onClick = onVerifyBackup)
            CompassPrimaryButton("Continue", modifier = Modifier.fillMaxWidth(), onClick = onContinue)
            onAbout?.let { CompassOutlineButton("Privacy and open-source notices", modifier = Modifier.fillMaxWidth(), onClick = it) }
        }
    }
}

@Composable
private fun WelcomeCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    body: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, CompassSecondary),
    ) {
        Column(Modifier.padding(14.dp)) {
            Icon(icon, contentDescription = null, tint = CompassPrimary, modifier = Modifier.size(26.dp))
            Spacer(Modifier.size(12.dp))
            Text(title, style = androidx.compose.material3.MaterialTheme.typography.titleMedium)
            Text("($subtitle)", style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = CompassMuted)
            Spacer(Modifier.size(10.dp))
            Text(body, style = androidx.compose.material3.MaterialTheme.typography.bodyLarge, color = CompassMuted)
        }
    }
}
