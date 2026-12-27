package com.northfield.cineslate.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min

class ContrastAuditTest {
    private fun contrastRatio(fg: Color, bg: Color): Double {
        val l1 = fg.luminance().toDouble()
        val l2 = bg.luminance().toDouble()
        val bright = max(l1, l2)
        val dark = min(l1, l2)
        return (bright + 0.05) / (dark + 0.05)
    }

    private fun assertWcagAa(label: String, fg: Color, bg: Color) {
        val ratio = contrastRatio(fg, bg)
        assertTrue("$label contrast $ratio < 4.5:1", ratio >= 4.5)
    }

    @Test
    fun lightColorScheme_meetsWcagAaContrast() {
        val c = CineLightColorScheme
        assertWcagAa("Light onBackground/background", c.onBackground, c.background)
        assertWcagAa("Light onSurface/surface", c.onSurface, c.surface)
        assertWcagAa("Light onSurfaceVariant/surface", c.onSurfaceVariant, c.surface)
        assertWcagAa("Light primary/surface", c.primary, c.surface)
        assertWcagAa("Light onPrimary/primary", c.onPrimary, c.primary)
        assertWcagAa("Light onPrimaryContainer/primaryContainer", c.onPrimaryContainer, c.primaryContainer)
        assertWcagAa("Light secondary/surface", c.secondary, c.surface)
        assertWcagAa("Light onSecondaryContainer/secondaryContainer", c.onSecondaryContainer, c.secondaryContainer)
        assertWcagAa("Light tertiary/surface", c.tertiary, c.surface)
    }

    @Test
    fun darkColorScheme_meetsWcagAaContrast() {
        val c = CineDarkColorScheme
        assertWcagAa("Dark onBackground/background", c.onBackground, c.background)
        assertWcagAa("Dark onSurface/surface", c.onSurface, c.surface)
        assertWcagAa("Dark onSurfaceVariant/surfaceContainer", c.onSurfaceVariant, c.surfaceContainer)
        assertWcagAa("Dark primary/surface", c.primary, c.surface)
        assertWcagAa("Dark onPrimary/primary", c.onPrimary, c.primary)
        assertWcagAa("Dark onPrimaryContainer/primaryContainer", c.onPrimaryContainer, c.primaryContainer)
        assertWcagAa("Dark secondary/surface", c.secondary, c.surface)
        assertWcagAa("Dark onSecondary/secondary", c.onSecondary, c.secondary)
        assertWcagAa("Dark tertiary/surface", c.tertiary, c.surface)
    }
}
