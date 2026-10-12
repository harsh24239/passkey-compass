package com.passkeycompass.ui.passkeys

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.passkeycompass.ui.components.CompassIconTile
import com.passkeycompass.ui.components.CompassNote
import com.passkeycompass.ui.components.CompassCard
import com.passkeycompass.ui.components.CompassOutlineButton
import com.passkeycompass.ui.theme.CompassMuted

@Composable
fun PasskeysScreen(onOpenGuide: ((String) -> Unit)? = null) {
    val uriHandler = LocalUriHandler.current
    var linkFailed by remember { mutableStateOf(false) }
    fun open(url: String) {
        linkFailed = runCatching { (onOpenGuide ?: uriHandler::openUri)(url) }.isFailure
    }
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        CompassIconTile(icon = Icons.Outlined.Key, large = true)
        Text("Passkey guidance", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { heading() })
        Text(
            "Passkey Compass stores passwords. It does not create, store, synchronize or recover passkeys. A service and your chosen passkey provider manage those.",
            style = MaterialTheme.typography.bodyLarge,
            color = CompassMuted,
        )
        CompassNote(
            text = "A passkey signs you into an account. A fingerprint unlocks this vault on this phone only.",
            icon = Icons.Outlined.Key,
        )
        GuidanceCard("What is a passkey?", "A passkey uses a cryptographic key pair to sign in to a particular service. Your provider keeps the private key; the service keeps the public key. You normally approve sign-in with your device's biometric or screen lock rather than typing a password.")
        GuidanceCard("Check the service first", "Open the service's official app or website yourself. Look in its account security settings for passkeys. Availability, supported providers and recovery options vary. Keep your existing sign-in and recovery options until you understand and test the new ones.")
        GuidanceCard("Plan for another device", "Some providers synchronize passkeys; others keep them on one device or security key. Learn your provider's transfer, account recovery and device-loss instructions. Passkey Compass's .pcbak file contains vault accounts, not provider-managed passkeys.")
        GuidanceCard("Three different jobs", "A passkey signs in to a service. Phone authentication unlocks this local password vault. A Passkey Compass backup file AND its separately held recovery key recover this vault on another phone. None replaces the other two.")
        Text("Official provider guides", style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
        Text("These open your browser or another app. Leaving Passkey Compass locks the vault. No website is contacted until you choose a link; provider features can change.", color = CompassMuted)
        CompassOutlineButton("Google · passkey help", modifier = Modifier.fillMaxWidth(), onClick = { open("https://support.google.com/accounts/answer/13548313") })
        CompassOutlineButton("Apple · passkey help", modifier = Modifier.fillMaxWidth(), onClick = { open("https://support.apple.com/guide/iphone/use-passkeys-to-sign-in-to-apps-and-websites-iphf538ea8d0/ios") })
        CompassOutlineButton("Microsoft · Windows passkeys", modifier = Modifier.fillMaxWidth(), onClick = { open("https://learn.microsoft.com/en-us/windows/security/identity-protection/passkeys/") })
        if (linkFailed) CompassNote("The guide could not be opened. Use your browser to visit the provider's official support site.", error = true)
    }
}

@Composable
private fun GuidanceCard(title: String, description: String) {
    CompassCard(modifier = Modifier.fillMaxWidth()) {
        Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
        Text(description, style = MaterialTheme.typography.bodyLarge, color = CompassMuted, modifier = Modifier.padding(top = 8.dp))
    }
}
