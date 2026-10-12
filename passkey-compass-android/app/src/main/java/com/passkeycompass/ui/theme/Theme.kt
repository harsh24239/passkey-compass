package com.passkeycompass.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val CompassLightColors = lightColorScheme(
    primary = CompassPrimary,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    primaryContainer = CompassSecondary,
    onPrimaryContainer = CompassForeground,
    secondary = CompassSecondary,
    onSecondary = CompassForeground,
    background = CompassBackground,
    onBackground = CompassForeground,
    surface = androidx.compose.ui.graphics.Color.White,
    onSurface = CompassForeground,
    surfaceVariant = CompassSecondary,
    onSurfaceVariant = CompassMuted,
    outline = CompassBorder,
    error = CompassErrorText,
    onError = androidx.compose.ui.graphics.Color.White,
)

private val CompassShapes = Shapes(
    small = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
    medium = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
    large = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
)

@Composable
fun PasskeyCompassTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CompassLightColors,
        typography = PasskeyCompassTypography,
        shapes = CompassShapes,
        content = content,
    )
}
