package com.passkeycompass.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.passkeycompass.navigation.AppDestination

private data class BottomTab(val destination: AppDestination, val label: String, val icon: ImageVector)

private val bottomTabs = listOf(
    BottomTab(AppDestination.Vault, "Vault", Icons.Outlined.Home),
    BottomTab(AppDestination.Recovery, "Recovery", Icons.Outlined.Shield),
    BottomTab(AppDestination.Passkeys, "Passkeys", Icons.Outlined.Key),
    BottomTab(AppDestination.Settings, "Settings", Icons.Outlined.Settings),
)

@Composable
fun CompassBottomBar(currentRoute: String, onTabSelected: (String) -> Unit, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, color = MaterialTheme.colorScheme.surface, shadowElevation = 8.dp) {
        Row(
            modifier = Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 8.dp, vertical = 8.dp).selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            bottomTabs.forEach { tab ->
                val selected = currentRoute == tab.destination.route
                val interaction = remember { MutableInteractionSource() }
                val hovered by interaction.collectIsHoveredAsState()
                val focused by interaction.collectIsFocusedAsState()
                val pressed by interaction.collectIsPressedAsState()
                val colors = MaterialTheme.colorScheme
                val background by animateColorAsState(
                    when {
                        pressed -> colors.primary.copy(alpha = 0.18f)
                        selected -> colors.primaryContainer
                        hovered || focused -> colors.primary.copy(alpha = 0.08f)
                        else -> Color.Transparent
                    }, tween(160), label = "tabBackground",
                )
                val iconScale by animateFloatAsState(
                    if (pressed) 0.94f else if (hovered || focused) 1.08f else 1f,
                    tween(160), label = "tabIconScale",
                )
                val iconLift by animateDpAsState(
                    if ((hovered || focused) && !pressed) (-2).dp else 0.dp,
                    tween(160), label = "tabIconLift",
                )
                val shape = RoundedCornerShape(16.dp)
                Column(
                    modifier = Modifier.weight(1f).heightIn(min = 72.dp).clip(shape)
                        .background(background)
                        .border(1.dp, if (focused) colors.primary else Color.Transparent, shape)
                        .pointerHoverIcon(PointerIcon.Hand)
                        .selectable(
                            selected = selected,
                            role = Role.Tab,
                            interactionSource = interaction,
                            indication = ripple(color = colors.primary),
                            onClick = { if (!selected) onTabSelected(tab.destination.route) },
                        )
                        .padding(horizontal = 2.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterVertically),
                ) {
                    Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) {
                        Icon(
                            tab.icon, contentDescription = null,
                            tint = if (selected || hovered || focused) colors.primary else colors.onSurfaceVariant,
                            modifier = Modifier.size(24.dp).graphicsLayer {
                                scaleX = iconScale
                                scaleY = iconScale
                                translationY = iconLift.toPx()
                            },
                        )
                    }
                    // Keep text outside all animated icon layers. It never fades or changes size.
                    // Allow wrapping at large font scales instead of clipping a fixed-height bar.
                    Text(
                        tab.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) colors.primary else colors.onSurface,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}
