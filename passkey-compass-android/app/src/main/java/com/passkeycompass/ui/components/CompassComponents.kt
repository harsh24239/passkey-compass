package com.passkeycompass.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import com.passkeycompass.ui.theme.CompassErrorBorder
import com.passkeycompass.ui.theme.CompassErrorSurface
import com.passkeycompass.ui.theme.CompassErrorText
import com.passkeycompass.ui.theme.CompassMuted
import com.passkeycompass.ui.theme.CompassPrimary
import com.passkeycompass.ui.theme.CompassSecondary
import com.passkeycompass.ui.theme.CompassWarningBorder
import com.passkeycompass.ui.theme.CompassWarningSurface
import com.passkeycompass.ui.theme.CompassWarningText

@Composable
fun CompassPrimaryButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = CompassPrimary,
            contentColor = Color.White,
        ),
        contentPadding = ButtonDefaults.ContentPadding,
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null)
            Spacer(Modifier.width(8.dp))
        }
        Text(text)
    }
}

@Composable
fun CompassOutlineButton(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    onClick: () -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = CompassPrimary),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null)
            Spacer(Modifier.width(8.dp))
        }
        Text(text)
    }
}

@Composable
fun CompassDangerButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = CompassErrorText),
        border = androidx.compose.foundation.BorderStroke(1.dp, CompassErrorBorder),
    ) {
        Text(text)
    }
}

@Composable
fun CompassTextButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    TextButton(onClick = onClick, modifier = modifier.heightIn(min = 48.dp)) { Text(text) }
}

@Composable
fun CompassCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        content = { Column(Modifier.padding(16.dp), content = content) },
    )
}

@Composable
fun CompassIconTile(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    large: Boolean = false,
    tileSize: Dp? = null,
    iconSize: Dp? = null,
    contentDescription: String? = null,
) {
    val resolvedTileSize = tileSize ?: if (large) 64.dp else 44.dp
    val resolvedIconSize = iconSize ?: if (large) 32.dp else 23.dp
    Surface(
        modifier = modifier.size(resolvedTileSize),
        shape = RoundedCornerShape(12.dp),
        color = CompassSecondary,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = CompassPrimary,
                modifier = Modifier.size(resolvedIconSize),
            )
        }
    }
}

@Composable
fun CompassNote(
    text: String,
    modifier: Modifier = Modifier,
    title: String? = null,
    warning: Boolean = false,
    error: Boolean = false,
    icon: ImageVector = Icons.Outlined.Info,
) {
    val background = when {
        error -> CompassErrorSurface
        warning -> CompassWarningSurface
        else -> Color.White
    }
    val foreground = when {
        error -> CompassErrorText
        warning -> CompassWarningText
        else -> CompassMuted
    }
    val border = when {
        error -> CompassErrorBorder
        warning -> CompassWarningBorder
        else -> MaterialTheme.colorScheme.outline
    }
    Surface(
        modifier = modifier.fillMaxWidth().semantics(mergeDescendants = true) {
            if (error || warning) liveRegion = LiveRegionMode.Polite
        },
        color = background,
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, border),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(icon, contentDescription = null, tint = foreground)
            Column(Modifier.weight(1f)) {
                if (title != null) Text(title, style = MaterialTheme.typography.labelLarge, color = foreground)
                Text(text, style = MaterialTheme.typography.bodyMedium, color = foreground)
            }
        }
    }
}

@Composable
fun CompassSectionHeading(
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
) {
    Column(modifier) {
        Text(title, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { heading() })
        if (description != null) {
            Spacer(Modifier.height(8.dp))
            Text(description, style = MaterialTheme.typography.bodyLarge, color = CompassMuted)
        }
    }
}

@Composable
fun RadioOption(
    title: String,
    description: String,
    selected: Boolean,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().heightIn(min = 48.dp).semantics(mergeDescendants = true) {
            role = Role.RadioButton
            this.selected = selected
        },
        shape = RoundedCornerShape(12.dp),
        color = if (selected) CompassSecondary else Color.White,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (selected) CompassPrimary else MaterialTheme.colorScheme.outline,
        ),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = null, tint = CompassPrimary, modifier = Modifier.size(26.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(description, style = MaterialTheme.typography.bodyLarge, color = CompassMuted)
            }
            Surface(
                modifier = Modifier.size(20.dp),
                shape = androidx.compose.foundation.shape.CircleShape,
                color = Color.Transparent,
                border = androidx.compose.foundation.BorderStroke(1.dp, if (selected) CompassPrimary else MaterialTheme.colorScheme.outline),
            ) {
                if (selected) Box(Modifier.padding(5.dp).background(CompassPrimary, androidx.compose.foundation.shape.CircleShape))
            }
        }
    }
}
