package com.miniverse.games.games.popacritter

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.miniverse.games.core.theme.ErrorRose
import com.miniverse.games.core.theme.WarningAmber
import com.miniverse.games.core.ui.GamePauseDialog
import com.miniverse.games.core.ui.GameResultDialog
import com.miniverse.games.core.ui.GameTopBar
import com.miniverse.games.core.ui.LifecyclePauseEffect
import kotlin.math.ceil

private val CritterAccent = Color(0xFF84CC16)

@Composable
fun PopACritterScreen(
    viewModel: PopACritterViewModel,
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
                title = "Pop-a-Critter",
                accentColor = CritterAccent,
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
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Column(
                modifier = Modifier.widthIn(max = 520.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${ceil(state.timeRemainingSec).toInt()}s left",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (state.timeRemainingSec <= 10f) ErrorRose else CritterAccent,
                    )
                    Text(
                        text = "Combo ${state.multiplier}x (${state.combo})",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (state.multiplier > 1) WarningAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(WarningAmber.copy(alpha = if (state.multiplier > 1) 0.16f else 0.06f))
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                    )
                }

                LinearProgressIndicator(
                    progress = { (state.timeRemainingSec / PopACritterLogic.ROUND_DURATION_SEC).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(50)),
                    color = if (state.timeRemainingSec <= 10f) ErrorRose else CritterAccent,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                )

                Text(
                    text = "Tap green & gold critters · Avoid spiky red bombs!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .border(
                            width = 1.dp,
                            color = CritterAccent.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(26.dp),
                        ),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        for (row in 0 until 3) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                for (col in 0 until 3) {
                                    val idx = row * 3 + col
                                    val slot = state.slots[idx]
                                    CritterHoleCell(
                                        slot = slot,
                                        onTap = { viewModel.onTapSlot(idx) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxSize()
                                            .testTag("critter_hole_$idx"),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (state.isPaused) {
        GamePauseDialog(
            gameTitle = "Pop-a-Critter",
            accentColor = CritterAccent,
            onResume = viewModel::resumeGame,
            onRestart = viewModel::restart,
            onHome = onNavigateHome,
        )
    }

    if (state.isGameOver && !state.isPaused) {
        GameResultDialog(
            title = "Time's Up!",
            subtitle = "45 seconds of high-speed reflex action.",
            scoreLabel = "Final Score",
            scoreValue = state.score.toString(),
            bestLabel = "Best",
            bestValue = state.bestScore.toString(),
            isNewBest = state.isNewBest,
            accentColor = CritterAccent,
            onPrimaryAction = viewModel::restart,
            onHome = onNavigateHome,
        )
    }
}

@Composable
private fun CritterHoleCell(
    slot: CritterSlot,
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val popScale by animateFloatAsState(
        targetValue = if (slot.isVisible) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "critterPop",
    )

    val holeSurface = MaterialTheme.colorScheme.surfaceVariant

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(holeSurface.copy(alpha = 0.65f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = androidx.compose.material3.ripple(),
                onClick = onTap,
            )
            .semantics {
                contentDescription = when (slot.activeKind) {
                    CritterKind.FRIENDLY -> "Friendly critter"
                    CritterKind.GOLDEN -> "Golden bonus critter"
                    CritterKind.PENALTY -> "Penalty bomb critter, do not tap"
                    null -> "Empty burrow"
                }
            },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Burrow pit
            drawOval(
                color = Color(0xFF0A0E1C).copy(alpha = 0.72f),
                topLeft = Offset(w * 0.14f, h * 0.62f),
                size = Size(w * 0.72f, h * 0.24f),
            )

            // Hit flash ring
            if (slot.hitFlashSec > 0f) {
                drawCircle(
                    color = CritterAccent.copy(alpha = (slot.hitFlashSec * 3f).coerceIn(0f, 0.4f)),
                    radius = w * 0.42f,
                    center = Offset(w * 0.5f, h * 0.5f),
                )
            }

            if (popScale > 0.05f && slot.activeKind != null) {
                val radius = w * 0.27f * popScale
                val cy = h * 0.68f - radius * 0.9f
                val cx = w * 0.50f

                when (slot.activeKind) {
                    CritterKind.FRIENDLY, CritterKind.GOLDEN -> {
                        val bodyColor = if (slot.activeKind == CritterKind.GOLDEN) {
                            Color(0xFFFBBF24)
                        } else {
                            CritterAccent
                        }
                        // Ears
                        drawCircle(bodyColor, radius * 0.34f, Offset(cx - radius * 0.7f, cy - radius * 0.68f))
                        drawCircle(bodyColor, radius * 0.34f, Offset(cx + radius * 0.7f, cy - radius * 0.68f))
                        // Head
                        drawCircle(bodyColor, radius, Offset(cx, cy))
                        // Eyes
                        drawCircle(Color.White, radius * 0.20f, Offset(cx - radius * 0.34f, cy - radius * 0.15f))
                        drawCircle(Color.White, radius * 0.20f, Offset(cx + radius * 0.34f, cy - radius * 0.15f))
                        drawCircle(Color(0xFF0F172A), radius * 0.10f, Offset(cx - radius * 0.34f, cy - radius * 0.15f))
                        drawCircle(Color(0xFF0F172A), radius * 0.10f, Offset(cx + radius * 0.34f, cy - radius * 0.15f))
                        // Nose
                        drawCircle(Color(0xFFFF6B6B), radius * 0.15f, Offset(cx, cy + radius * 0.18f))
                    }
                    CritterKind.PENALTY -> {
                        // Spiky dark-red bomb critter
                        val spikeLen = radius * 1.3f
                        drawLine(ErrorRose, Offset(cx - spikeLen, cy), Offset(cx + spikeLen, cy), 6f, StrokeCap.Round)
                        drawLine(ErrorRose, Offset(cx, cy - spikeLen), Offset(cx, cy + spikeLen), 6f, StrokeCap.Round)
                        drawCircle(ErrorRose, radius, Offset(cx, cy))
                        // Angry eyes
                        drawLine(
                            Color.White,
                            Offset(cx - radius * 0.45f, cy - radius * 0.25f),
                            Offset(cx - radius * 0.15f, cy - radius * 0.08f),
                            4f,
                            StrokeCap.Round,
                        )
                        drawLine(
                            Color.White,
                            Offset(cx + radius * 0.45f, cy - radius * 0.25f),
                            Offset(cx + radius * 0.15f, cy - radius * 0.08f),
                            4f,
                            StrokeCap.Round,
                        )
                    }
                }
            }
        }
    }
}
