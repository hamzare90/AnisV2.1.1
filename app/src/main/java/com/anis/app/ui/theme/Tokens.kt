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
    background = Color(0xFF0A1024),
    backgroundBottom = Color(0xFF120A2A),
    surface = Color(0xFF141B3A),
    surfaceElevated = Color(0xFF1A2246),
    textPrimary = Color(0xFFF6F2FF),
    textSecondary = Color(0xFFA9A5C8),
    gold = Color(0xFFE7C87D),
    purple = Color(0xFF9B7BFF),
    purpleDeep = Color(0xFF4A2FA8),
    hairline = Color(0x33E7C87D),
    glassFill = Color(0xE6141B3A),
    glassBorder = Color(0x66E7C87D),
    navFill = Color(0xF00C1230),
    navActivePill = Color(0x4D9B7BFF),
    onAccent = Color(0xFF12082B)
)

val AnisLight = AnisColors(
    isDark = false,
    background = Color(0xFFF7F4FF),
    backgroundBottom = Color(0xFFEFE9FF),
    surface = Color(0xFFFFFFFF),
    surfaceElevated = Color(0xFFF1EDFF),
    textPrimary = Color(0xFF191430),
    textSecondary = Color(0xFF5B5678),
    gold = Color(0xFF8A6A1F),
    purple = Color(0xFF6C4CE0),
    purpleDeep = Color(0xFF4A2FA8),
    hairline = Color(0x33C9C2E4),
    glassFill = Color(0xFFFFFFFF),
    glassBorder = Color(0x66C9C2E4),
    navFill = Color(0xFFFDFBFF),
    navActivePill = Color(0x336C4CE0),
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
    displaySmall = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.Bold, fontSize = 30.sp),
    headlineMedium = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.Bold, fontSize = 24.sp),
    titleLarge = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.Bold, fontSize = 19.sp),
    titleMedium = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
    bodyLarge = TextStyle(fontFamily = Cairo, fontSize = 15.sp),
    bodyMedium = TextStyle(fontFamily = Cairo, fontSize = 14.sp),
    labelMedium = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.Medium, fontSize = 12.sp),
    labelSmall = TextStyle(fontFamily = Cairo, fontWeight = FontWeight.Medium, fontSize = 11.sp)
)

@Composable
fun AnisTheme(dark: Boolean = true, content: @Composable () -> Unit) {
    val colors = if (dark) AnisDark else AnisLight
    CompositionLocalProvider(LocalAnisColors provides colors) {
        MaterialTheme(colorScheme = scheme(colors), typography = AnisTypography, content = content)
    }
}
