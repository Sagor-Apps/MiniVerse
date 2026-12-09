package com.miniverse.games.games.reactiontest

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.miniverse.games.core.theme.ErrorRose
import com.miniverse.games.core.theme.SuccessGreen
import com.miniverse.games.core.theme.WarningAmber
import com.miniverse.games.core.ui.GamePauseDialog
import com.miniverse.games.core.ui.GameResultDialog
import com.miniverse.games.core.ui.GameTopBar
import com.miniverse.games.core.ui.LifecyclePauseEffect

private val ReactionAccent = Color(0xFF2DD4BF)

@Composable
fun ReactionTestScreen(
    viewModel: ReactionTestViewModel,
    onNavigateHome: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LifecyclePauseEffect(onPause = viewModel::pauseGame)

    val padTargetColor = when (state.phase) {
        ReactionPhase.IDLE -> MaterialTheme.colorScheme.surface
        ReactionPhase.WAITING -> ErrorRose.copy(alpha = 0.88f)
        ReactionPhase.GO -> SuccessGreen
        ReactionPhase.TOO_EARLY -> WarningAmber
        ReactionPhase.ATTEMPT_RESULT -> ReactionAccent.copy(alpha = 0.22f)
        ReactionPhase.ROUND_COMPLETE -> ReactionAccent.copy(alpha = 0.22f)
    }

    val padColor by animateColorAsState(
        targetValue = padTargetColor,
        animationSpec = tween(durationMillis = if (state.phase == ReactionPhase.GO) 30 else 180),
        label = "reactionPadColor",
    )

    val bestText = if (state.bestAverageMs == 0) "--" else "${state.bestAverageMs}ms"
    val avgText = if (state.averageMs == 0) "--" else "${state.averageMs}ms"

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            GameTopBar(
                title = "Reaction Test",
                accentColor = ReactionAccent,
                scoreLabel = "Avg",
                scoreValue = avgText,
                bestLabel = "Best",
                bestValue = bestText,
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
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Attempt chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    for (i in 0 until state.totalAttempts) {
                        val ms = state.attemptsMs.getOrNull(i)
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp,
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(
                                    text = "#${i + 1}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = ms?.let { "${it}ms" } ?: "--",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (ms != null) ReactionAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }

                // Giant tap area
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(28.dp))
                        .background(padColor)
                        .border(
                            width = 2.dp,
                            color = ReactionAccent.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(28.dp),
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = androidx.compose.material3.ripple(),
                            onClick = viewModel::onPadTap,
                        )
                        .padding(24.dp)
                        .testTag("reaction_tap_zone"),
                    contentAlignment = Alignment.Center,
                ) {
                    val isDarkSurface = state.phase == ReactionPhase.WAITING ||
                        state.phase == ReactionPhase.GO ||
                        state.phase == ReactionPhase.TOO_EARLY
                    val contentColor = if (isDarkSurface) Color.White else MaterialTheme.colorScheme.onSurface

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        val icon = when (state.phase) {
                            ReactionPhase.WAITING -> Icons.Rounded.HourglassTop
                            ReactionPhase.GO -> Icons.Rounded.Bolt
                            ReactionPhase.TOO_EARLY -> Icons.Rounded.WarningAmber
                            else -> Icons.Rounded.TouchApp
                        }

                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .background(contentColor.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = contentColor,
                                modifier = Modifier.size(40.dp),
                            )
                        }

                        when (state.phase) {
                            ReactionPhase.IDLE -> {
                                Text(
                                    text = "Attempt ${state.currentAttemptNumber} of ${state.totalAttempts}",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = contentColor,
                                )
                                Text(
                                    text = "Tap anywhere here, wait for green, then tap as fast as you can!",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                )
                            }
                            ReactionPhase.WAITING -> {
                                Text(
                                    text = "Wait for Green...",
                                    style = MaterialTheme.typography.displayMedium,
                                    color = Color.White,
                                )
                                Text(
                                    text = "Steady! Don't tap yet.",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Color.White.copy(alpha = 0.9f),
                                )
                            }
                            ReactionPhase.GO -> {
                                Text(
                                    text = "TAP NOW!",
                                    style = MaterialTheme.typography.displayLarge,
                                    color = Color.White,
                                )
                            }
                            ReactionPhase.TOO_EARLY -> {
                                Text(
                                    text = "Too Early!",
                                    style = MaterialTheme.typography.displayMedium,
                                    color = Color.White,
                                )
                                Text(
                                    text = "Tap to retry attempt ${state.currentAttemptNumber}",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Color.White.copy(alpha = 0.92f),
                                )
                            }
                            ReactionPhase.ATTEMPT_RESULT -> {
                                Text(
                                    text = "${state.lastAttemptMs} ms",
                                    style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = ReactionAccent,
                                )
                                Text(
                                    text = "${ReactionTestLogic.ratingLabel(state.lastAttemptMs)} · Tap for next attempt",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center,
                                )
                            }
                            ReactionPhase.ROUND_COMPLETE -> {
                                Spacer(modifier = Modifier.height(4.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (state.isPaused) {
        GamePauseDialog(
            gameTitle = "Reaction Test",
            accentColor = ReactionAccent,
            onResume = viewModel::resumeGame,
            onRestart = viewModel::restart,
            onHome = onNavigateHome,
        )
    }

    if (state.phase == ReactionPhase.ROUND_COMPLETE && !state.isPaused) {
        val rating = ReactionTestLogic.ratingLabel(state.averageMs)
        GameResultDialog(
            title = "$rating Reflexes!",
            subtitle = "Average across ${state.totalAttempts} attempts.",
            scoreLabel = "Average",
            scoreValue = "${state.averageMs}ms",
            bestLabel = "Best Avg",
            bestValue = if (state.bestAverageMs == 0) "${state.averageMs}ms" else "${state.bestAverageMs}ms",
            isNewBest = state.isNewBest,
            accentColor = ReactionAccent,
            onPrimaryAction = viewModel::restart,
            onHome = onNavigateHome,
        )
    }
}
