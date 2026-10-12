package com.passkeycompass.ui.theme

import androidx.compose.ui.graphics.Color
import kotlin.math.pow
import kotlin.test.Test
import kotlin.test.assertTrue

class ColorContrastTest {
    @Test fun `normal text and button labels meet WCAG AA contrast in the shipped palette`() {
        for ((foreground, background) in listOf(
            CompassForeground to CompassBackground, CompassForeground to Color.White,
            CompassMuted to CompassBackground, CompassMuted to Color.White,
            Color.White to CompassPrimary, CompassErrorText to CompassErrorSurface,
            CompassWarningText to CompassWarningSurface,
        )) {
            val a = luminance(foreground)
            val b = luminance(background)
            assertTrue((maxOf(a, b) + 0.05) / (minOf(a, b) + 0.05) >= 4.5, "Normal text contrast fell below 4.5:1")
        }
    }
    private fun luminance(color: Color): Double {
        fun linear(channel: Float): Double = channel.toDouble().let { if (it <= 0.04045) it / 12.92 else ((it + 0.055) / 1.055).pow(2.4) }
        return 0.2126 * linear(color.red) + 0.7152 * linear(color.green) + 0.0722 * linear(color.blue)
    }
}
