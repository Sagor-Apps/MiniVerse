package com.miniverse.games.core.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Primary Brand Gradient: Purple -> Blue -> Teal
val BrandPurple = Color(0xFF8B5CF6)
val BrandBlue = Color(0xFF3B82F6)
val BrandTeal = Color(0xFF14B8A6)
val BrandCyan = Color(0xFF22D3EE)

// Dark Theme Palette (Deep Navy / Near-Black)
val DarkBackground = Color(0xFF0A0C18)
val DarkSurface = Color(0xFF111528)
val DarkSurfaceVariant = Color(0xFF1A203B)
val DarkSurfaceElevated = Color(0xFF22294A)
val DarkOutline = Color(0xFF2E375E)
val DarkTextPrimary = Color(0xFFF3F6FF)
val DarkTextSecondary = Color(0xFFA2ACD0)

// Light Theme Palette
val LightBackground = Color(0xFFF4F6FC)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFE7ECF8)
val LightOutline = Color(0xFFD0D7EC)
val LightTextPrimary = Color(0xFF11162B)
val LightTextSecondary = Color(0xFF566080)

// Semantic Colors
val SuccessGreen = Color(0xFF10B981)
val WarningAmber = Color(0xFFF59E0B)
val ErrorRose = Color(0xFFF43F5E)

object MiniVerseBrushes {
    val primaryGradient: Brush = Brush.linearGradient(
        colors = listOf(BrandPurple, BrandBlue, BrandTeal),
    )

    val subtleDarkBackdrop: Brush = Brush.verticalGradient(
        colors = listOf(Color(0xFF0E1225), Color(0xFF080A14)),
    )

    val subtleLightBackdrop: Brush = Brush.verticalGradient(
        colors = listOf(Color(0xFFF6F8FF), Color(0xFFECEFF9)),
    )
}
