package com.miniverse.games.games.skyhop

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.miniverse.games.core.ui.GamePauseDialog
import com.miniverse.games.core.ui.GameResultDialog
import com.miniverse.games.core.ui.GameTopBar
import com.miniverse.games.core.ui.LifecyclePauseEffect

private val SkyAccent = Color(0xFF0EA5E9)
private val SkyCyan = Color(0xFF22D3EE)
private val PipeGreen = Color(0xFF10B981)
private val PipeTeal = Color(0xFF0F766E)
private val BeakAmber = Color(0xFFFBBF24)

@Composable
fun SkyHopScreen(
    viewModel: SkyHopViewModel,
    onNavigateHome: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LifecyclePauseEffect(onPause = viewModel::pauseGame)

    LaunchedEffect(state.isPaused, state.isGameOver) {
        if (state.isPaused || state.isGameOver) return@LaunchedEffect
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
                title = "Sky Hop",
                accentColor = SkyAccent,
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
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = Color(0xFF0B132B),
                tonalElevation = 4.dp,
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxSize()
                    .border(
                        width = 1.5.dp,
                        color = SkyAccent.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(26.dp),
                    )
                    .clip(RoundedCornerShape(26.dp))
                    .pointerInput(Unit) {
                        detectTapGestures(onPress = {
                            viewModel.flap()
                        })
                    }
                    .testTag("sky_hop_canvas"),
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    SkyHopCanvas(state = state)

                    if (!state.isStarted && !state.isGameOver && !state.isPaused) {
                        Text(
                            text = "Tap anywhere to soar",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(top = 120.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color.Black.copy(alpha = 0.45f))
                                .padding(horizontal = 20.dp, vertical = 10.dp),
                        )
                    }
                }
            }
        }
    }

    if (state.isPaused) {
        GamePauseDialog(
            gameTitle = "Sky Hop",
            accentColor = SkyAccent,
            onResume = viewModel::resumeGame,
            onRestart = viewModel::restart,
            onHome = onNavigateHome,
        )
    }

    if (state.isGameOver && !state.isPaused) {
        GameResultDialog(
            title = "Flight Ended",
            subtitle = "You cleared ${state.score} sky gates.",
            scoreLabel = "Score",
            scoreValue = state.score.toString(),
            bestLabel = "Best",
            bestValue = state.bestScore.toString(),
            isNewBest = state.isNewBest,
            accentColor = SkyAccent,
            onPrimaryAction = viewModel::restart,
            onHome = onNavigateHome,
        )
    }
}

@Composable
private fun SkyHopCanvas(state: SkyHopUiState) {
    val skyBrush = Brush.verticalGradient(
        listOf(Color(0xFF0B132B), Color(0xFF162A56), Color(0xFF1B436E))
    )
    val pipeBrush = Brush.horizontalGradient(listOf(PipeGreen, PipeTeal))
    val birdBrush = Brush.linearGradient(listOf(SkyCyan, SkyAccent))

    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val groundY = SkyHopLogic.GROUND_Y * h

        // Sky backdrop
        drawRect(brush = skyBrush, size = Size(w, h))

        // Far parallax layer: glowing clouds / stars
        val farShift = (state.parallaxOffset * 0.25f) % 1f
        for (i in 0 until 5) {
            val cx = (((i * 0.28f - farShift + 1f) % 1f)) * w
            val cy = (0.14f + (i % 3) * 0.12f) * h
            drawOval(
                color = Color.White.copy(alpha = 0.08f),
                topLeft = Offset(cx - w * 0.09f, cy),
                size = Size(w * 0.18f, h * 0.045f),
            )
        }

        // Mid parallax layer: distant city/hill ridges
        val midShift = (state.parallaxOffset * 0.55f) % 1f
        for (i in -1..4) {
            val rx = (i * 0.28f - midShift * 0.28f) * w
            val ridgeH = (0.12f + ((i + 4) % 3) * 0.04f) * h
            drawRoundRect(
                color = Color(0xFF1F3B73).copy(alpha = 0.55f),
                topLeft = Offset(rx, groundY - ridgeH),
                size = Size(w * 0.24f, ridgeH + 10f),
                cornerRadius = CornerRadius(18f, 18f),
            )
        }

        // Pipes
        for (pipe in state.pipes) {
            val px = pipe.x * w
            val pw = pipe.width * w
            val gapTop = (pipe.gapCenterY - pipe.gapHeight / 2f) * h
            val gapBottom = (pipe.gapCenterY + pipe.gapHeight / 2f) * h
            val capH = h * 0.028f

            // Top pipe
            if (gapTop > 0f) {
                drawRoundRect(
                    brush = pipeBrush,
                    topLeft = Offset(px, -10f),
                    size = Size(pw, gapTop + 10f),
                    cornerRadius = CornerRadius(10f, 10f),
                )
                drawRoundRect(
                    color = Color(0xFF34D399),
                    topLeft = Offset(px - 5f, gapTop - capH),
                    size = Size(pw + 10f, capH),
                    cornerRadius = CornerRadius(8f, 8f),
                )
            }

            // Bottom pipe
            val bottomH = (groundY - gapBottom).coerceAtLeast(0f)
            if (bottomH > 0f) {
                drawRoundRect(
                    brush = pipeBrush,
                    topLeft = Offset(px, gapBottom),
                    size = Size(pw, bottomH + 6f),
                    cornerRadius = CornerRadius(10f, 10f),
                )
                drawRoundRect(
                    color = Color(0xFF34D399),
                    topLeft = Offset(px - 5f, gapBottom),
                    size = Size(pw + 10f, capH),
                    cornerRadius = CornerRadius(8f, 8f),
                )
            }
        }

        // Foreground ground strip with fast parallax stripes
        drawRect(
            color = Color(0xFF0F292E),
            topLeft = Offset(0f, groundY),
            size = Size(w, h - groundY),
        )
        drawRect(
            color = PipeGreen,
            topLeft = Offset(0f, groundY),
            size = Size(w, 8f),
        )
        val groundShift = (state.parallaxOffset * 1.0f) % 0.12f
        var stripeX = -groundShift * w
        while (stripeX < w) {
            drawRect(
                color = Color.White.copy(alpha = 0.09f),
                topLeft = Offset(stripeX, groundY + 14f),
                size = Size(w * 0.05f, 8f),
            )
            stripeX += w * 0.12f
        }

        // Character bird with velocity-based rotation
        val birdCenter = Offset(SkyHopLogic.BIRD_X * w, state.birdY * h)
        val birdR = SkyHopLogic.BIRD_RADIUS * w
        rotate(degrees = state.birdRotationDeg, pivot = birdCenter) {
            // Soft outer glow
            drawCircle(
                color = SkyCyan.copy(alpha = 0.28f),
                radius = birdR * 1.4f,
                center = birdCenter,
            )
            // Body
            drawCircle(
                brush = birdBrush,
                radius = birdR,
                center = birdCenter,
            )
            // Wing
            drawOval(
                color = Color.White.copy(alpha = 0.85f),
                topLeft = Offset(birdCenter.x - birdR * 0.65f, birdCenter.y - birdR * 0.1f),
                size = Size(birdR * 0.9f, birdR * 0.55f),
            )
            // Eye
            drawCircle(
                color = Color.White,
                radius = birdR * 0.30f,
                center = Offset(birdCenter.x + birdR * 0.38f, birdCenter.y - birdR * 0.25f),
            )
            drawCircle(
                color = Color(0xFF0F172A),
                radius = birdR * 0.14f,
                center = Offset(birdCenter.x + birdR * 0.45f, birdCenter.y - birdR * 0.25f),
            )
            // Beak
            val beak = Path().apply {
                moveTo(birdCenter.x + birdR * 0.85f, birdCenter.y - birdR * 0.12f)
                lineTo(birdCenter.x + birdR * 1.45f, birdCenter.y + birdR * 0.08f)
                lineTo(birdCenter.x + birdR * 0.85f, birdCenter.y + birdR * 0.28f)
                close()
            }
            drawPath(beak, BeakAmber)
        }
    }
}
