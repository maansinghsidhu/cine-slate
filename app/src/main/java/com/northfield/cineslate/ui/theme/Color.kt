// Standard Compose Color.kt houses CinePalette alongside light/dark Material 3 color schemes.
@file:Suppress("MatchingDeclarationName")

package com.northfield.cineslate.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

object CinePalette {
    val LightSurface = Color(0xFFF3F4F6)
    val LightSurfaceLowest = Color(0xFFFFFFFF)
    val LightSurfaceLow = Color(0xFFEDF0F2)
    val LightSurfaceContainer = Color(0xFFE5E7EB)
    val LightSurfaceHigh = Color(0xFFDADEE3)
    val LightInk = Color(0xFF111318)
    val LightMutedInk = Color(0xFF4B5563)
    val LightRecRed = Color(0xFFC62828)
    val LightRecRedContainer = Color(0xFFFADBD8)
    val LightRecRedOnContainer = Color(0xFF7F1D1D)
    val LightAmberInk = Color(0xFF8A5A00)
    val LightAmberFill = Color(0xFFFFB300)
    val LightAmberOnFill = Color(0xFF1C1400)
    val LightMonitorBlue = Color(0xFF1D4ED8)
    val LightOutline = Color(0xFF6B7280)
    val LightOutlineSubtle = Color(0xFFD1D5DB)

    val DarkSurface = Color(0xFF0E1013)
    val DarkSurfaceLowest = Color(0xFF090A0C)
    val DarkSurfaceLow = Color(0xFF13161A)
    val DarkSurfaceContainer = Color(0xFF171A1F)
    val DarkSurfaceHigh = Color(0xFF21252C)
    val DarkInk = Color(0xFFF3F4F6)
    val DarkMutedInk = Color(0xFF9CA3AF)
    val DarkRecRed = Color(0xFFFF6B66)
    val DarkRecOnRed = Color(0xFF2B0404)
    val DarkRecContainer = Color(0xFF991B1B)
    val DarkRecOnContainer = Color(0xFFFEE2E2)
    val DarkAmber = Color(0xFFFFB300)
    val DarkAmberOn = Color(0xFF1E1400)
    val DarkAmberContainer = Color(0xFF452C00)
    val DarkAmberOnContainer = Color(0xFFFFDF8E)
    val DarkMonitorBlue = Color(0xFF60A5FA)
    val DarkOutline = Color(0xFF6B7280)
    val DarkOutlineSubtle = Color(0xFF2D323B)

    // Slate Hardware Tally Accent (used exclusively as indicator / non-text LED accent or with dark/light high-contrast pairs)
    val TallyLedRed = Color(0xFFE53935)
    val TallyLedGreen = Color(0xFF16A34A)
}

val CineLightColorScheme = lightColorScheme(
    primary = CinePalette.LightRecRed,
    onPrimary = Color.White,
    primaryContainer = CinePalette.LightRecRedContainer,
    onPrimaryContainer = CinePalette.LightRecRedOnContainer,
    secondary = CinePalette.LightAmberInk,
    onSecondary = Color.White,
    secondaryContainer = CinePalette.LightAmberFill,
    onSecondaryContainer = CinePalette.LightAmberOnFill,
    tertiary = CinePalette.LightMonitorBlue,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFDBEAFE),
    onTertiaryContainer = Color(0xFF1E3A8A),
    background = CinePalette.LightSurface,
    onBackground = CinePalette.LightInk,
    surface = CinePalette.LightSurface,
    onSurface = CinePalette.LightInk,
    surfaceVariant = CinePalette.LightSurfaceContainer,
    onSurfaceVariant = CinePalette.LightMutedInk,
    surfaceContainerLowest = CinePalette.LightSurfaceLowest,
    surfaceContainerLow = CinePalette.LightSurfaceLow,
    surfaceContainer = CinePalette.LightSurfaceContainer,
    surfaceContainerHigh = CinePalette.LightSurfaceHigh,
    outline = CinePalette.LightOutline,
    outlineVariant = CinePalette.LightOutlineSubtle,
    error = Color(0xFFB91C1C),
    onError = Color.White,
)

val CineDarkColorScheme = darkColorScheme(
    primary = CinePalette.DarkRecRed,
    onPrimary = CinePalette.DarkRecOnRed,
    primaryContainer = CinePalette.DarkRecContainer,
    onPrimaryContainer = CinePalette.DarkRecOnContainer,
    secondary = CinePalette.DarkAmber,
    onSecondary = CinePalette.DarkAmberOn,
    secondaryContainer = CinePalette.DarkAmberContainer,
    onSecondaryContainer = CinePalette.DarkAmberOnContainer,
    tertiary = CinePalette.DarkMonitorBlue,
    onTertiary = Color(0xFF081B38),
    tertiaryContainer = Color(0xFF1E3A8A),
    onTertiaryContainer = Color(0xFFDBEAFE),
    background = CinePalette.DarkSurface,
    onBackground = CinePalette.DarkInk,
    surface = CinePalette.DarkSurface,
    onSurface = CinePalette.DarkInk,
    surfaceVariant = CinePalette.DarkSurfaceContainer,
    onSurfaceVariant = CinePalette.DarkMutedInk,
    surfaceContainerLowest = CinePalette.DarkSurfaceLowest,
    surfaceContainerLow = CinePalette.DarkSurfaceLow,
    surfaceContainer = CinePalette.DarkSurfaceContainer,
    surfaceContainerHigh = CinePalette.DarkSurfaceHigh,
    outline = CinePalette.DarkOutline,
    outlineVariant = CinePalette.DarkOutlineSubtle,
    error = Color(0xFFFCA5A5),
    onError = Color(0xFF3F0707),
)
