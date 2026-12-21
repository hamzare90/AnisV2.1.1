package com.anis.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * The one place the Anis palette is defined. Every screen reads colours from these tokens through
 * [AnisTheme.colors]; no screen holds its own hex values.
 */
data class AnisColors(
    val isDark: Boolean,
    val background: Color,
    val backgroundBottom: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val gold: Color,
    val purple: Color,
    val purpleDeep: Color,
    val hairline: Color,
    val glassFill: Color,
    val glassBorder: Color,
    val navFill: Color,
    val navActivePill: Color,
    val onAccent: Color
)

val AnisDark = AnisColors(
    isDark = true,
    background = Color(0xFF0B1220),
    // Night navy into deep purple: the ground the glass is seen through.
    backgroundBottom = Color(0xFF1B1136),
    surface = Color(0xFF131C2E),
    surfaceElevated = Color(0xFF182338),
    textPrimary = Color(0xFFF5EFE1),
    textSecondary = Color(0xFFA9A6C0),
    gold = Color(0xFFE3B341),
    purple = Color(0xFF3FA796),
    purpleDeep = Color(0xFF1E2B44),
    hairline = Color(0x1FFFFFFF),
    glassFill = Color(0xE6131C2E),
    glassBorder = Color(0x24FFFFFF),
    navFill = Color(0xF0131C2E),
    navActivePill = Color(0x29E3B341),
    onAccent = Color(0xFF14181F)
)

val AnisLight = AnisColors(
    isDark = false,
    background = Color(0xFFFBF7EE),
    // Cream into warm sand.
    backgroundBottom = Color(0xFFEFE0C4),
    surface = Color(0xFFFFFFFF),
    surfaceElevated = Color(0xFFF6F1E6),
    textPrimary = Color(0xFF14181F),
    textSecondary = Color(0xFF5C6270),
    gold = Color(0xFF806013),
    purple = Color(0xFF0E6B5C),
    purpleDeep = Color(0xFFE9E2D2),
    hairline = Color(0x1F14181F),
    glassFill = Color(0xFFFFFFFF),
    glassBorder = Color(0x1F14181F),
    navFill = Color(0xFFFDFBF5),
    navActivePill = Color(0x1F806013),
    onAccent = Color(0xFFFFFFFF)
)

val LocalAnisColors = staticCompositionLocalOf { AnisDark }

object AnisTheme {
    val colors: AnisColors
        @Composable get() = LocalAnisColors.current
}

private fun scheme(c: AnisColors) = if (c.isDark) darkColorScheme(
    primary = c.purple,
    onPrimary = c.onAccent,
    primaryContainer = c.purpleDeep,
    onPrimaryContainer = c.textPrimary,
    secondary = c.gold,
    onSecondary = c.onAccent,
    background = c.background,
    onBackground = c.textPrimary,
    surface = c.surface,
    onSurface = c.textPrimary,
    surfaceVariant = c.surfaceElevated,
    onSurfaceVariant = c.textSecondary,
    outline = c.hairline
) else lightColorScheme(
    primary = c.purple,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEDE7FF),
    onPrimaryContainer = Color(0xFF241357),
    secondary = c.gold,
    onSecondary = Color.White,
    background = c.background,
    onBackground = c.textPrimary,
    surface = c.surface,
    onSurface = c.textPrimary,
    surfaceVariant = c.surfaceElevated,
    onSurfaceVariant = c.textSecondary,
    outline = c.hairline
)

private val AnisTypography = Typography(
    displayLarge = AnisType.display,
    displayMedium = AnisType.displaySmall,
    displaySmall = AnisType.displaySmall,
    headlineLarge = AnisType.headline,
    headlineMedium = AnisType.headline,
    headlineSmall = AnisType.headlineSmall,
    titleLarge = AnisType.headlineSmall,
    titleMedium = AnisType.title,
    titleSmall = AnisType.label,
    bodyLarge = AnisType.body,
    bodyMedium = AnisType.bodySmall,
    bodySmall = AnisType.caption,
    labelLarge = AnisType.label,
    labelMedium = AnisType.caption,
    labelSmall = AnisType.caption
)

@Composable
fun AnisTheme(dark: Boolean = true, content: @Composable () -> Unit) {
    val colors = if (dark) AnisDark else AnisLight
    CompositionLocalProvider(LocalAnisColors provides colors) {
        MaterialTheme(colorScheme = scheme(colors), typography = AnisTypography, content = content)
    }
}
