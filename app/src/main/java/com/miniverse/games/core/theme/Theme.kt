package com.miniverse.games.core.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.miniverse.games.core.model.ThemeMode

private val MiniVerseDarkColorScheme = darkColorScheme(
    primary = BrandPurple,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF2A1F5D),
    onPrimaryContainer = Color(0xFFE7DCFF),
    secondary = BrandBlue,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF172E5A),
    onSecondaryContainer = Color(0xFFD5E4FF),
    tertiary = BrandTeal,
    onTertiary = Color(0xFF042622),
    tertiaryContainer = Color(0xFF0F3D39),
    onTertiaryContainer = Color(0xFFBAF7EE),
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    surfaceContainerHigh = DarkSurfaceElevated,
    outline = DarkOutline,
    error = ErrorRose,
    onError = Color.White,
)

private val MiniVerseLightColorScheme = lightColorScheme(
    primary = BrandPurple,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEDE7FE),
    onPrimaryContainer = Color(0xFF2D116B),
    secondary = BrandBlue,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDBEAFE),
    onSecondaryContainer = Color(0xFF0E2C66),
    tertiary = BrandTeal,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFCCFBF1),
    onTertiaryContainer = Color(0xFF073B35),
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    surfaceContainerHigh = Color(0xFFF0F3FB),
    outline = LightOutline,
    error = ErrorRose,
    onError = Color.White,
)

val MiniVerseShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun MiniVerseTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit,
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    MaterialTheme(
        colorScheme = if (isDark) MiniVerseDarkColorScheme else MiniVerseLightColorScheme,
        typography = MiniVerseTypography,
        shapes = MiniVerseShapes,
        content = content,
    )
}
