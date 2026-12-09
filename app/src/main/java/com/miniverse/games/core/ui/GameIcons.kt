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
                val gridColor = accentColor.copy(alpha = 0.35f)
                drawLine(gridColor, Offset(w * 0.5f, h * 0.12f), Offset(w * 0.5f, h * 0.88f), w * 0.05f, StrokeCap.Round)
                drawLine(gridColor, Offset(w * 0.12f, h * 0.5f), Offset(w * 0.88f, h * 0.5f), w * 0.05f, StrokeCap.Round)
                drawLine(brush, Offset(w * 0.18f, h * 0.18f), Offset(w * 0.38f, h * 0.38f), w * 0.085f, StrokeCap.Round)
                drawLine(brush, Offset(w * 0.38f, h * 0.18f), Offset(w * 0.18f, h * 0.38f), w * 0.085f, StrokeCap.Round)
                drawCircle(
                    color = secondaryColor,
                    radius = w * 0.125f,
                    center = Offset(w * 0.72f, h * 0.72f),
                    style = stroke,
                )
            }

            GameIconType.MEMORY_MATCH -> {
                drawRoundRect(
                    color = secondaryColor.copy(alpha = 0.45f),
                    topLeft = Offset(w * 0.36f, h * 0.14f),
                    size = Size(w * 0.50f, h * 0.64f),
                    cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
                )
                drawRoundRect(
                    brush = brush,
                    topLeft = Offset(w * 0.14f, h * 0.22f),
                    size = Size(w * 0.54f, h * 0.68f),
                    cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
                )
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
                drawCircle(Color.White, radius = w * 0.035f, center = Offset(w * 0.78f, h * 0.33f))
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
                drawCircle(Color.White, radius = w * 0.065f, center = Offset(w * 0.50f, h * 0.60f))
                drawRoundRect(
                    brush = brush,
                    topLeft = Offset(w * 0.25f, h * 0.78f),
                    size = Size(w * 0.50f, h * 0.10f),
                    cornerRadius = CornerRadius(h * 0.05f, h * 0.05f),
                )
            }

            GameIconType.SKY_HOP -> {
                // Two sky pipes + flying bird body
                drawRoundRect(
                    color = accentColor.copy(alpha = 0.45f),
                    topLeft = Offset(w * 0.66f, h * 0.08f),
                    size = Size(w * 0.18f, h * 0.28f),
                    cornerRadius = CornerRadius(w * 0.05f, w * 0.05f),
                )
                drawRoundRect(
                    color = accentColor.copy(alpha = 0.45f),
                    topLeft = Offset(w * 0.66f, h * 0.58f),
                    size = Size(w * 0.18f, h * 0.34f),
                    cornerRadius = CornerRadius(w * 0.05f, w * 0.05f),
                )
                // Bird body & wing
                drawCircle(brush = brush, radius = w * 0.19f, center = Offset(w * 0.36f, h * 0.48f))
                val beak = Path().apply {
                    moveTo(w * 0.53f, h * 0.44f)
                    lineTo(w * 0.65f, h * 0.49f)
                    lineTo(w * 0.53f, h * 0.54f)
                    close()
                }
                drawPath(beak, Color(0xFFFBBF24))
                drawCircle(Color.White, radius = w * 0.05f, center = Offset(w * 0.42f, h * 0.42f))
                drawCircle(Color(0xFF0F172A), radius = w * 0.025f, center = Offset(w * 0.43f, h * 0.42f))
            }

            GameIconType.SUDOKU -> {
                val pad = w * 0.14f
                val boxSize = w - pad * 2f
                val step = boxSize / 3f
                drawRoundRect(
                    color = accentColor.copy(alpha = 0.18f),
                    topLeft = Offset(pad, pad),
                    size = Size(boxSize, boxSize),
                    cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
                )
                drawRoundRect(
                    brush = brush,
                    topLeft = Offset(pad, pad),
                    size = Size(boxSize, boxSize),
                    cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
                    style = Stroke(width = w * 0.06f),
                )
                for (i in 1..2) {
                    drawLine(accentColor, Offset(pad + step * i, pad), Offset(pad + step * i, pad + boxSize), w * 0.045f)
                    drawLine(accentColor, Offset(pad, pad + step * i), Offset(pad + boxSize, pad + step * i), w * 0.045f)
                }
                drawCircle(secondaryColor, radius = w * 0.055f, center = Offset(pad + step * 0.5f, pad + step * 0.5f))
                drawCircle(Color.White.copy(alpha = 0.9f), radius = w * 0.055f, center = Offset(pad + step * 1.5f, pad + step * 1.5f))
                drawCircle(accentColor, radius = w * 0.055f, center = Offset(pad + step * 2.5f, pad + step * 2.5f))
            }

            GameIconType.MINESWEEPER -> {
                val cx = w * 0.5f
                val cy = h * 0.52f
                val r = w * 0.22f
                val spike = w * 0.34f
                val stroke = Stroke(width = w * 0.07f, cap = StrokeCap.Round)
                drawLine(secondaryColor, Offset(cx - spike, cy), Offset(cx + spike, cy), stroke.width, StrokeCap.Round)
                drawLine(secondaryColor, Offset(cx, cy - spike), Offset(cx, cy + spike), stroke.width, StrokeCap.Round)
                val diag = spike * 0.707f
                drawLine(accentColor, Offset(cx - diag, cy - diag), Offset(cx + diag, cy + diag), stroke.width, StrokeCap.Round)
                drawLine(accentColor, Offset(cx + diag, cy - diag), Offset(cx - diag, cy + diag), stroke.width, StrokeCap.Round)
                drawCircle(brush = brush, radius = r, center = Offset(cx, cy))
                drawCircle(Color.White.copy(alpha = 0.85f), radius = w * 0.055f, center = Offset(cx - r * 0.35f, cy - r * 0.35f))
            }

            GameIconType.POP_A_CRITTER -> {
                // Hole mound + cute critter head popping out
                drawOval(
                    color = accentColor.copy(alpha = 0.30f),
                    topLeft = Offset(w * 0.14f, h * 0.62f),
                    size = Size(w * 0.72f, h * 0.24f),
                )
                drawCircle(brush = brush, radius = w * 0.24f, center = Offset(w * 0.50f, h * 0.48f))
                // Ears
                drawCircle(accentColor, radius = w * 0.08f, center = Offset(w * 0.30f, h * 0.29f))
                drawCircle(secondaryColor, radius = w * 0.08f, center = Offset(w * 0.70f, h * 0.29f))
                // Eyes & nose
                drawCircle(Color.White, radius = w * 0.045f, center = Offset(w * 0.42f, h * 0.45f))
                drawCircle(Color.White, radius = w * 0.045f, center = Offset(w * 0.58f, h * 0.45f))
                drawCircle(Color(0xFF0F172A), radius = w * 0.022f, center = Offset(w * 0.42f, h * 0.45f))
                drawCircle(Color(0xFF0F172A), radius = w * 0.022f, center = Offset(w * 0.58f, h * 0.45f))
                drawCircle(Color(0xFFFF6B6B), radius = w * 0.04f, center = Offset(w * 0.50f, h * 0.54f))
            }

            GameIconType.REACTION_TEST -> {
                val bolt = Path().apply {
                    moveTo(w * 0.56f, h * 0.12f)
                    lineTo(w * 0.26f, h * 0.54f)
                    lineTo(w * 0.48f, h * 0.54f)
                    lineTo(w * 0.40f, h * 0.88f)
                    lineTo(w * 0.74f, h * 0.44f)
                    lineTo(w * 0.52f, h * 0.44f)
                    close()
                }
                drawCircle(
                    color = accentColor.copy(alpha = 0.18f),
                    radius = w * 0.38f,
                    center = Offset(w * 0.5f, h * 0.5f),
                )
                drawPath(bolt, brush = brush)
            }

            GameIconType.COLOR_MATCH -> {
                drawCircle(
                    color = accentColor.copy(alpha = 0.85f),
                    radius = w * 0.22f,
                    center = Offset(w * 0.38f, h * 0.42f),
                )
                drawCircle(
                    color = secondaryColor.copy(alpha = 0.85f),
                    radius = w * 0.22f,
                    center = Offset(w * 0.62f, h * 0.42f),
                )
                drawCircle(
                    color = Color(0xFF38BDF8).copy(alpha = 0.85f),
                    radius = w * 0.22f,
                    center = Offset(w * 0.50f, h * 0.62f),
                )
            }

            GameIconType.MATH_QUIZ -> {
                val strokeW = w * 0.09f
                // Plus top-left
                drawLine(accentColor, Offset(w * 0.20f, h * 0.32f), Offset(w * 0.42f, h * 0.32f), strokeW, StrokeCap.Round)
                drawLine(accentColor, Offset(w * 0.31f, h * 0.21f), Offset(w * 0.31f, h * 0.43f), strokeW, StrokeCap.Round)
                // Multiply top-right
                drawLine(secondaryColor, Offset(w * 0.58f, h * 0.22f), Offset(w * 0.78f, h * 0.42f), strokeW, StrokeCap.Round)
                drawLine(secondaryColor, Offset(w * 0.78f, h * 0.22f), Offset(w * 0.58f, h * 0.42f), strokeW, StrokeCap.Round)
                // Equals bottom
                drawLine(brush, Offset(w * 0.26f, h * 0.62f), Offset(w * 0.74f, h * 0.62f), strokeW, StrokeCap.Round)
                drawLine(brush, Offset(w * 0.26f, h * 0.76f), Offset(w * 0.74f, h * 0.76f), strokeW, StrokeCap.Round)
            }

            GameIconType.WORD_SEARCH -> {
                val pad = w * 0.14f
                val cell = (w - pad * 2f) / 3f
                // Highlighted diagonal word pill
                drawLine(
                    brush = brush,
                    start = Offset(pad + cell * 0.5f, pad + cell * 0.5f),
                    end = Offset(pad + cell * 2.5f, pad + cell * 2.5f),
                    strokeWidth = w * 0.19f,
                    cap = StrokeCap.Round,
                )
                for (r in 0 until 3) {
                    for (c in 0 until 3) {
                        val cx = pad + (c + 0.5f) * cell
                        val cy = pad + (r + 0.5f) * cell
                        val onDiag = r == c
                        drawCircle(
                            color = if (onDiag) Color.White else accentColor.copy(alpha = 0.45f),
                            radius = w * 0.06f,
                            center = Offset(cx, cy),
                        )
                    }
                }
            }

            GameIconType.PATTERN_PULSE -> {
                val pad = w * 0.12f
                val gap = w * 0.08f
                val cell = (w - pad * 2 - gap) / 2f
                val r = CornerRadius(w * 0.12f, w * 0.12f)
                drawRoundRect(Color(0xFF10B981), Offset(pad, pad), Size(cell, cell), r)
                drawRoundRect(Color(0xFFEF4444), Offset(pad + cell + gap, pad), Size(cell, cell), r)
                drawRoundRect(Color(0xFFF59E0B), Offset(pad, pad + cell + gap), Size(cell, cell), r)
                drawRoundRect(Color(0xFF3B82F6), Offset(pad + cell + gap, pad + cell + gap), Size(cell, cell), r)
                drawCircle(
                    color = Color.White.copy(alpha = 0.90f),
                    radius = w * 0.09f,
                    center = Offset(w * 0.5f, h * 0.5f),
                )
            }

            GameIconType.CONNECT_FOUR -> {
                drawRoundRect(
                    color = secondaryColor.copy(alpha = 0.30f),
                    topLeft = Offset(w * 0.12f, h * 0.16f),
                    size = Size(w * 0.76f, h * 0.68f),
                    cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
                )
                val discR = w * 0.105f
                val xs = listOf(w * 0.30f, w * 0.50f, w * 0.70f)
                val ys = listOf(h * 0.35f, h * 0.62f)
                drawCircle(accentColor, discR, Offset(xs[0], ys[1]))
                drawCircle(Color(0xFFFACC15), discR, Offset(xs[1], ys[1]))
                drawCircle(accentColor, discR, Offset(xs[2], ys[1]))
                drawCircle(accentColor, discR, Offset(xs[1], ys[0]))
                drawCircle(Color(0xFFFACC15), discR, Offset(xs[0], ys[0]))
                drawCircle(secondaryColor, discR, Offset(xs[2], ys[0]))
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

        drawCircle(
            color = Color.White.copy(alpha = 0.88f),
            radius = w * 0.032f,
            center = Offset(w * 0.29f, h * 0.62f),
        )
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
