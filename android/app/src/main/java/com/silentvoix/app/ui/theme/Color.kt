package com.silentvoix.app.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Visual direction: a calm utility. Near-neutral greys carry the page; one deep green marks the
// action you can take. Secondary roles are neutral on purpose, so colour never decorates: the
// muted tile red (tertiary) is kept only for favourites. Every text/background pair is checked
// against WCAG AA by PaletteContrastTest.

internal val LightColors = lightColorScheme(
    primary = Color(0xFF1E5A43),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE2EEE7),
    onPrimaryContainer = Color(0xFF0B2A1E),
    secondary = Color(0xFF4A524E),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFECEDEA),
    onSecondaryContainer = Color(0xFF1B1D1C),
    tertiary = Color(0xFF9C3D30),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF6E7E3),
    onTertiaryContainer = Color(0xFF3D0F08),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
    background = Color(0xFFFAFAF8),
    onBackground = Color(0xFF1B1D1C),
    surface = Color(0xFFFAFAF8),
    onSurface = Color(0xFF1B1D1C),
    surfaceVariant = Color(0xFFECEDEA),
    onSurfaceVariant = Color(0xFF555A57),
    outline = Color(0xFF7A7F7C),
    outlineVariant = Color(0xFFDADBD7),
    inverseSurface = Color(0xFF2E312F),
    inverseOnSurface = Color(0xFFF1F2EF),
    inversePrimary = Color(0xFF8FCBAE),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFFFFFFFF),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF5F5F2),
    surfaceContainer = Color(0xFFF0F0ED),
    surfaceContainerHigh = Color(0xFFEAEBE7),
    surfaceContainerHighest = Color(0xFFE3E4E0),
)

internal val DarkColors = darkColorScheme(
    primary = Color(0xFF8FCBAE),
    onPrimary = Color(0xFF003825),
    primaryContainer = Color(0xFF1F4636),
    onPrimaryContainer = Color(0xFFC6EBD8),
    secondary = Color(0xFFB9C2BD),
    onSecondary = Color(0xFF232926),
    secondaryContainer = Color(0xFF2A2E2C),
    onSecondaryContainer = Color(0xFFE3E5E2),
    tertiary = Color(0xFFF2B3A6),
    onTertiary = Color(0xFF561E14),
    tertiaryContainer = Color(0xFF6E2E22),
    onTertiaryContainer = Color(0xFFFFDAD2),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = Color(0xFFF9DEDC),
    background = Color(0xFF121413),
    onBackground = Color(0xFFE3E5E2),
    surface = Color(0xFF121413),
    onSurface = Color(0xFFE3E5E2),
    surfaceVariant = Color(0xFF2C302E),
    onSurfaceVariant = Color(0xFFB9BEBA),
    outline = Color(0xFF858B87),
    outlineVariant = Color(0xFF343836),
    inverseSurface = Color(0xFFE3E5E2),
    inverseOnSurface = Color(0xFF2E312F),
    inversePrimary = Color(0xFF1E5A43),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFF383C3A),
    surfaceContainerLowest = Color(0xFF0D0F0E),
    surfaceContainerLow = Color(0xFF1A1C1B),
    surfaceContainer = Color(0xFF1E211F),
    surfaceContainerHigh = Color(0xFF282B29),
    surfaceContainerHighest = Color(0xFF333634),
)

/**
 * Colours for the gesture capture stage: a near-black viewfinder in both themes, so the framing
 * area reads as the focus of the app rather than another surface. Its guide is a pale green.
 */
object StagePalette {
    val Ink = Color(0xFF111614)
    /** Hairline around the stage so it separates from a dark page. */
    val InkEdge = Color(0xFF2A322E)
    /** Bottom scrim behind live captions, over the camera image. */
    val CaptionScrim = Color(0xE6111614)
    val Guide = Color(0xFFB9E6CB)
    val GuideIdle = Color(0xFF7E8984)
    val OnInk = Color(0xFFEEF2F0)
    val OnInkMuted = Color(0xFFAEB8B3)
    /** Error tone on the stage (camera/permission failures). */
    val Error = Color(0xFFFFB4A8)
    val ErrorSoft = Color(0x33FF8A70)
}
