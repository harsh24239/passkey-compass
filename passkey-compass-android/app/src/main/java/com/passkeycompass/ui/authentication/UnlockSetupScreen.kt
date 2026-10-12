package com.passkeycompass.ui.authentication

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.passkeycompass.domain.UnlockMethod
import com.passkeycompass.ui.components.CompassNote
import com.passkeycompass.ui.components.CompassPrimaryButton
import com.passkeycompass.ui.components.CompassSectionHeading
import com.passkeycompass.ui.components.RadioOption
import com.passkeycompass.ui.theme.CompassMuted

@Composable
fun UnlockSetupScreen(
    selectedMethod: UnlockMethod,
    onMethodSelected: (UnlockMethod) -> Unit,
    onConfirm: () -> Unit,
    errorMessage: String?,
    isChanging: Boolean,
    isAuthenticating: Boolean = false,
) {
    Column(
        modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        CompassSectionHeading(
            title = if (isChanging) "Change preferred unlock" else "Choose preferred unlock",
            description = "Choose how to unlock this phone. Android will confirm the change.",
        )
        Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.widthIn(max = 520.dp).selectableGroup()) {
            RadioOption(
                title = "Fingerprint or face",
                description = "Use a supported fingerprint or face unlock",
                selected = selectedMethod == UnlockMethod.BIOMETRIC,
                icon = Icons.Outlined.Fingerprint,
                onClick = { onMethodSelected(UnlockMethod.BIOMETRIC) },
            )
            RadioOption(
                title = "Phone screen lock",
                description = "PIN, pattern, or password",
                selected = selectedMethod == UnlockMethod.DEVICE_CREDENTIAL,
                icon = Icons.Outlined.PhoneAndroid,
                onClick = { onMethodSelected(UnlockMethod.DEVICE_CREDENTIAL) },
            )
        }
        CompassNote(
            text = "Both supported biometrics and your screen lock can unlock this phone. Recovery uses a separate backup and key.",
            icon = Icons.Outlined.Info,
        )
        if (errorMessage != null) {
            CompassNote(
                text = errorMessage,
                title = "Unlock did not complete",
                error = true,
                icon = Icons.Outlined.Info,
            )
        }
        CompassPrimaryButton(
            text = if (selectedMethod == UnlockMethod.BIOMETRIC) "Use fingerprint or face" else "Use phone screen lock",
            modifier = Modifier.fillMaxWidth(),
            enabled = !isAuthenticating,
            onClick = onConfirm,
        )
        Text(
            "Android handles authentication. Passkey Compass never receives your biometric or screen-lock data.",
            style = MaterialTheme.typography.bodyMedium,
            color = CompassMuted,
        )
    }
}
