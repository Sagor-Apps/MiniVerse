package com.miniverse.games.games.brickbreaker

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.miniverse.games.core.theme.BrandPurple
import com.miniverse.games.core.theme.ErrorRose
import com.miniverse.games.core.theme.SuccessGreen
import com.miniverse.games.core.theme.WarningAmber
import com.miniverse.games.core.ui.GamePauseDialog
import com.miniverse.games.core.ui.GameResultDialog
import com.miniverse.games.core.ui.GameTopBar
import com.miniverse.games.core.ui.LifecyclePauseEffect

private val BrickAccent = Color(0xFF38BDF8)

private val brickPalette = listOf(
    Color(0xFFF43F5E),
    Color(0xFFF59E0B),
    Color(0xFF10B981),
    Color(0xFF38BDF8),
    Color(0xFF8B5CF6),
    Color(0xFFEC4899),
)

@Composable
fun BrickBreakerScreen(
    viewModel: BrickBreakerViewModel,
    onNavigateHome: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LifecyclePauseEffect(onPause = viewModel::pauseGame)

    LaunchedEffect(state.isPaused, state.isGameOver, state.isVictory) {
        if (state.isPaused || state.isGameOver || state.isVictory) return@LaunchedEffect
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dt = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    viewModel.onFrame(dt)
                }
                lastNanos = frameNanos
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            GameTopBar(
                title = "Brick Breaker",
                accentColor = BrickAccent,
                scoreLabel = "Score",
                scoreValue = state.score.toString(),
                bestLabel = "Best",
                bestValue = state.bestScore.toString(),
                onBack = onNavigateHome,
                onPause = viewModel::pauseGame,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 540.dp)
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Level ${state.level} / ${state.totalLevels}",
                        style = MaterialTheme.typography.titleMedium,
                        color = BrickAccent,
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        repeat(state.lives) {
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = "Life",
                                tint = ErrorRose,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }

                // Active power-up badges
                if (state.widePaddleRemainingSec > 0f || state.slowBallRemainingSec > 0f) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (state.widePaddleRemainingSec > 0f) {
                            PowerUpBadge("Wide Paddle ${state.widePaddleRemainingSec.toInt() + 1}s", BrickAccent)
                        }
                        if (state.slowBallRemainingSec > 0f) {
                            PowerUpBadge("Slow Ball ${state.slowBallRemainingSec.toInt() + 1}s", WarningAmber)
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    BrickBreakerCanvas(
                        state = state,
                        onMovePaddle = viewModel::movePaddleTo,
                        onLaunchBall = viewModel::launchBall,
                    )

                    if (!state.ballLaunched && !state.isGameOver && !state.isVictory && !state.isPaused) {
                        Text(
                            text = "Tap to launch · Drag to move paddle",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 84.dp)
                                .clip(RoundedCornerShape(50))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f))
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                    }
                }
            }
        }
    }

    if (state.isPaused) {
        GamePauseDialog(
            gameTitle = "Brick Breaker",
            accentColor = BrickAccent,
            onResume = viewModel::resumeGame,
            onRestart = viewModel::restart,
            onHome = onNavigateHome,
        )
    }

    if (state.isVictory && !state.isPaused) {
        GameResultDialog(
            title = "All Levels Cleared!",
            subtitle = "You conquered all ${state.totalLevels} arcade stages!",
            scoreLabel = "Final Score",
            scoreValue = state.score.toString(),
            bestLabel = "Best",
            bestValue = state.bestScore.toString(),
            isNewBest = state.isNewBest,
            accentColor = BrickAccent,
            onPrimaryAction = viewModel::restart,
            onHome = onNavigateHome,
        )
    } else if (state.isGameOver && !state.isPaused) {
        GameResultDialog(
            title = "Game Over",
            subtitle = "Reached Level ${state.level}.",
            scoreLabel = "Final Score",
            scoreValue = state.score.toString(),
            bestLabel = "Best",
            bestValue = state.bestScore.toString(),
            isNewBest = state.isNewBest,
            accentColor = BrickAccent,
            onPrimaryAction = viewModel::restart,
            onHome = onNavigateHome,
        )
    }
}

@Composable
private fun PowerUpBadge(text: String, color: Color) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = color,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.16f))
            .padding(horizontal = 10.dp, vertical = 4.dp),
    )
}

@Composable
private fun BrickBreakerCanvas(
    state: BrickBreakerUiState,
    onMovePaddle: (Float) -> Unit,
    onLaunchBall: () -> Unit,
) {
    val arenaColor = MaterialTheme.colorScheme.surface
    val paddleBrush = Brush.horizontalGradient(listOf(BrandPurple, BrickAccent))

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = arenaColor,
        tonalElevation = 4.dp,
        modifier = Modifier
            .fillMaxSize()
            .border(
                width = 1.5.dp,
                color = BrickAccent.copy(alpha = 0.30f),
                shape = RoundedCornerShape(24.dp),
            )
            .clip(RoundedCornerShape(24.dp))
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    if (size.width > 0) {
                        onMovePaddle(offset.x / size.width.toFloat())
                    }
                    onLaunchBall()
                }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    if (size.width > 0) {
                        onMovePaddle(change.position.x / size.width.toFloat())
                    }
                }
            }
            .testTag("brick_breaker_canvas"),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Bricks
            for (brick in state.bricks) {
                val baseColor = brickPalette[brick.colorIndex % brickPalette.size]
                val alpha = when (brick.hitPoints) {
                    1 -> 0.85f
                    2 -> 0.95f
                    else -> 1f
                }
                val topLeft = Offset(brick.left * w, brick.top * h)
                val brickSize = Size(brick.width * w, brick.height * h)
                drawRoundRect(
                    color = baseColor.copy(alpha = alpha),
                    topLeft = topLeft,
                    size = brickSize,
                    cornerRadius = CornerRadius(8f, 8f),
                )
                // Multi-hit armor bar
                if (brick.hitPoints > 1) {
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.45f),
                        topLeft = Offset(topLeft.x + 6f, topLeft.y + 4f),
                        size = Size((brickSize.width - 12f) * (brick.hitPoints / brick.maxHitPoints.toFloat()), 4f),
                        cornerRadius = CornerRadius(2f, 2f),
                    )
                }
            }

            // Falling Power-ups
            for (pu in state.powerUps) {
                val puColor = when (pu.type) {
                    PowerUpType.WIDE_PADDLE -> BrickAccent
                    PowerUpType.SLOW_BALL -> WarningAmber
                    PowerUpType.EXTRA_LIFE -> SuccessGreen
                }
                val cx = pu.x * w
                val cy = pu.y * h
                val pr = pu.radius * w
                drawCircle(color = puColor.copy(alpha = 0.28f), radius = pr * 1.4f, center = Offset(cx, cy))
                drawCircle(color = puColor, radius = pr, center = Offset(cx, cy))
            }

            // Paddle
            val paddleW = state.paddleWidth * w
            val paddleH = BrickBreakerLogic.PADDLE_HEIGHT * h
            val paddleLeft = state.paddleX * w - paddleW / 2f
            val paddleTop = state.paddleY * h - paddleH / 2f
            drawRoundRect(
                brush = paddleBrush,
                topLeft = Offset(paddleLeft, paddleTop),
                size = Size(paddleW, paddleH),
                cornerRadius = CornerRadius(paddleH / 2f, paddleH / 2f),
            )

            // Ball + subtle glow
            val ballCenter = Offset(state.ballX * w, state.ballY * h)
            val ballR = state.ballRadius * w
            drawCircle(
                color = BrickAccent.copy(alpha = 0.30f),
                radius = ballR * 1.6f,
                center = ballCenter,
            )
            drawCircle(
                color = Color.White,
                radius = ballR,
                center = ballCenter,
            )
        }
    }
}
