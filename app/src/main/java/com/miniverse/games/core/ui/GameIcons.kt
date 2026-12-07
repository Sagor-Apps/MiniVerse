package com.miniverse.games.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import com.miniverse.games.core.model.GameIconType
import com.miniverse.games.core.theme.BrandBlue
import com.miniverse.games.core.theme.BrandPurple
import com.miniverse.games.core.theme.BrandTeal

/**
 * Crisp Canvas-drawn icon for each mini-game card (zero external bitmap assets).
 */
@Composable
fun GameArtIcon(
    iconType: GameIconType,
    accentColor: Color,
    secondaryColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val brush = Brush.linearGradient(listOf(accentColor, secondaryColor))

        when (iconType) {
            GameIconType.TIC_TAC_TOE -> {
                val stroke = Stroke(width = w * 0.08f, cap = StrokeCap.Round)
                // Subtle 2x2 grid lines
                val gridColor = accentColor.copy(alpha = 0.35f)
                drawLine(gridColor, Offset(w * 0.5f, h * 0.12f), Offset(w * 0.5f, h * 0.88f), w * 0.05f, StrokeCap.Round)
                drawLine(gridColor, Offset(w * 0.12f, h * 0.5f), Offset(w * 0.88f, h * 0.5f), w * 0.05f, StrokeCap.Round)
                // X in top-left
                drawLine(brush, Offset(w * 0.18f, h * 0.18f), Offset(w * 0.38f, h * 0.38f), w * 0.085f, StrokeCap.Round)
                drawLine(brush, Offset(w * 0.38f, h * 0.18f), Offset(w * 0.18f, h * 0.38f), w * 0.085f, StrokeCap.Round)
                // O in bottom-right
                drawCircle(
                    color = secondaryColor,
                    radius = w * 0.125f,
                    center = Offset(w * 0.72f, h * 0.72f),
                    style = stroke,
                )
            }

            GameIconType.MEMORY_MATCH -> {
                // Back tilted card
                drawRoundRect(
                    color = secondaryColor.copy(alpha = 0.45f),
                    topLeft = Offset(w * 0.36f, h * 0.14f),
                    size = Size(w * 0.50f, h * 0.64f),
                    cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
                )
                // Front card
                drawRoundRect(
                    brush = brush,
                    topLeft = Offset(w * 0.14f, h * 0.22f),
                    size = Size(w * 0.54f, h * 0.68f),
                    cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
                )
                // Diamond glyph inside front card
                val cx = w * 0.41f
                val cy = h * 0.56f
                val r = w * 0.13f
                val diamond = Path().apply {
                    moveTo(cx, cy - r)
                    lineTo(cx + r, cy)
                    lineTo(cx, cy + r)
                    lineTo(cx - r, cy)
                    close()
                }
                drawPath(diamond, color = Color.White.copy(alpha = 0.92f))
            }

            GameIconType.GAME_2048 -> {
                val pad = w * 0.10f
                val gap = w * 0.07f
                val cell = (w - pad * 2 - gap) / 2f
                val radius = CornerRadius(w * 0.10f, w * 0.10f)
                drawRoundRect(accentColor.copy(alpha = 0.30f), Offset(pad, pad), Size(cell, cell), radius)
                drawRoundRect(accentColor.copy(alpha = 0.55f), Offset(pad + cell + gap, pad), Size(cell, cell), radius)
                drawRoundRect(secondaryColor.copy(alpha = 0.65f), Offset(pad, pad + cell + gap), Size(cell, cell), radius)
                drawRoundRect(brush, Offset(pad + cell + gap, pad + cell + gap), Size(cell, cell), radius)
                // Spark dot on active merged tile
                drawCircle(
                    color = Color.White.copy(alpha = 0.9f),
                    radius = w * 0.055f,
                    center = Offset(pad + cell + gap + cell * 0.5f, pad + cell + gap + cell * 0.5f),
                )
            }

            GameIconType.SNAKE -> {
                val path = Path().apply {
                    moveTo(w * 0.20f, h * 0.72f)
                    lineTo(w * 0.56f, h * 0.72f)
                    lineTo(w * 0.56f, h * 0.36f)
                    lineTo(w * 0.76f, h * 0.36f)
                }
                drawPath(
                    path = path,
                    brush = brush,
                    style = Stroke(width = w * 0.16f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
                // Eye on head
                drawCircle(Color.White, radius = w * 0.035f, center = Offset(w * 0.78f, h * 0.33f))
                // Food orb
                drawCircle(Color(0xFFFF6B6B), radius = w * 0.08f, center = Offset(w * 0.26f, h * 0.30f))
            }

            GameIconType.BRICK_BREAKER -> {
                val brickW = w * 0.24f
                val brickH = h * 0.13f
                val r = CornerRadius(w * 0.04f, w * 0.04f)
                drawRoundRect(accentColor, Offset(w * 0.12f, h * 0.18f), Size(brickW, brickH), r)
                drawRoundRect(secondaryColor, Offset(w * 0.38f, h * 0.18f), Size(brickW, brickH), r)
                drawRoundRect(accentColor.copy(alpha = 0.7f), Offset(w * 0.64f, h * 0.18f), Size(brickW, brickH), r)
                drawRoundRect(secondaryColor.copy(alpha = 0.75f), Offset(w * 0.24f, h * 0.35f), Size(brickW, brickH), r)
                drawRoundRect(accentColor, Offset(w * 0.52f, h * 0.35f), Size(brickW, brickH), r)
                // Ball
                drawCircle(Color.White, radius = w * 0.065f, center = Offset(w * 0.50f, h * 0.60f))
                // Paddle
                drawRoundRect(
                    brush = brush,
                    topLeft = Offset(w * 0.25f, h * 0.78f),
                    size = Size(w * 0.50f, h * 0.10f),
                    cornerRadius = CornerRadius(h * 0.05f, h * 0.05f),
                )
            }
        }
    }
}

/**
 * Stylized MiniVerse "M" controller emblem drawn cleanly with Compose Canvas.
 */
@Composable
fun MiniVerseLogoCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val gradient = Brush.linearGradient(listOf(BrandPurple, BrandBlue, BrandTeal))

        val mPath = Path().apply {
            moveTo(w * 0.14f, h * 0.80f)
            lineTo(w * 0.25f, h * 0.22f)
            lineTo(w * 0.39f, h * 0.22f)
            lineTo(w * 0.50f, h * 0.45f)
            lineTo(w * 0.61f, h * 0.22f)
            lineTo(w * 0.75f, h * 0.22f)
            lineTo(w * 0.86f, h * 0.80f)
            lineTo(w * 0.72f, h * 0.80f)
            lineTo(w * 0.65f, h * 0.43f)
            lineTo(w * 0.50f, h * 0.68f)
            lineTo(w * 0.35f, h * 0.43f)
            lineTo(w * 0.28f, h * 0.80f)
            close()
        }
        drawPath(path = mPath, brush = gradient)

        // Controller D-pad accent
        drawCircle(
            color = Color.White.copy(alpha = 0.88f),
            radius = w * 0.032f,
            center = Offset(w * 0.29f, h * 0.62f),
        )
        // Controller action dots
        drawCircle(
            color = Color.White.copy(alpha = 0.88f),
            radius = w * 0.025f,
            center = Offset(w * 0.70f, h * 0.59f),
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.88f),
            radius = w * 0.025f,
            center = Offset(w * 0.74f, h * 0.65f),
        )
    }
}
