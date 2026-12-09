package com.miniverse.games.games.patternpulse

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.miniverse.games.core.ui.GamePauseDialog
import com.miniverse.games.core.ui.GameResultDialog
import com.miniverse.games.core.ui.GameTopBar
import com.miniverse.games.core.ui.LifecyclePauseEffect

private val PulseAccent = Color(0xFFC084FC)

private val padBaseColors = listOf(
    Color(0xFF10B981), // Emerald
    Color(0xFFEF4444), // Rose Red
    Color(0xFFF59E0B), // Amber Gold
    Color(0xFF3B82F6), // Electric Blue
)

private val padNames = listOf("Green pad", "Red pad", "Amber pad", "Blue pad")

@Composable
fun PatternPulseScreen(
    viewModel: PatternPulseViewModel,
    onNavigateHome: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LifecyclePauseEffect(onPause = viewModel::pauseGame)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            GameTopBar(
                title = "Pattern Pulse",
                accentColor = PulseAccent,
                scoreLabel = "Round",
                scoreValue = state.round.toString(),
                bestLabel = "Best",
                bestValue = state.bestRounds.toString(),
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
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Column(
                modifier = Modifier.widthIn(max = 480.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                val statusText = when (state.phase) {
                    PulsePhase.READY -> "Press Start to hear the first pattern"
                    PulsePhase.WATCHING -> "Watch & Listen (${state.sequence.size} steps)..."
                    PulsePhase.REPEATING -> "Your Turn! (${state.inputIndex}/${state.sequence.size})"
                    PulsePhase.GAME_OVER -> "Wrong Pad!"
                }

                Text(
                    text = statusText,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = if (state.phase == PulsePhase.REPEATING) PulseAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .border(
                            width = 1.dp,
                            color = PulseAccent.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(28.dp),
                        ),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        for (row in 0 until 2) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                for (col in 0 until 2) {
                                    val padIndex = row * 2 + col
                                    PulsePad(
                                        padIndex = padIndex,
                                        isLit = state.activePad == padIndex,
                                        enabled = state.phase == PulsePhase.REPEATING && !state.isPaused,
                                        onClick = { viewModel.onPadTap(padIndex) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxSize()
                                            .testTag("pulse_pad_$padIndex"),
                                    )
                                }
                            }
                        }
                    }
                }

                if (state.phase == PulsePhase.READY) {
                    Button(
                        onClick = viewModel::startGame,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("pulse_start_button"),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PulseAccent),
                    ) {
                        Text(
                            text = "Start Sequence",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.height(54.dp))
                }
            }
        }
    }

    if (state.isPaused) {
        GamePauseDialog(
            gameTitle = "Pattern Pulse",
            accentColor = PulseAccent,
            onResume = viewModel::resumeGame,
            onRestart = viewModel::restart,
            onHome = onNavigateHome,
        )
    }

    if (state.phase == PulsePhase.GAME_OVER && !state.isPaused) {
        GameResultDialog(
            title = "Sequence Broken!",
            subtitle = "You memorized ${state.round} rounds in a row.",
            scoreLabel = "Rounds",
            scoreValue = state.round.toString(),
            bestLabel = "Best",
            bestValue = state.bestRounds.toString(),
            isNewBest = state.isNewBest,
            accentColor = PulseAccent,
            onPrimaryAction = viewModel::restart,
            onHome = onNavigateHome,
        )
    }
}

@Composable
private fun PulsePad(
    padIndex: Int,
    isLit: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val base = padBaseColors[padIndex]
    val bgColor by animateColorAsState(
        targetValue = if (isLit) base else base.copy(alpha = 0.34f),
        animationSpec = tween(durationMillis = 120),
        label = "padGlow",
    )
    val scale by animateFloatAsState(
        targetValue = if (isLit) 1.03f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "padScale",
    )

    Box(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(24.dp))
            .background(bgColor)
            .border(
                width = if (isLit) 3.dp else 1.5.dp,
                color = if (isLit) Color.White.copy(alpha = 0.88f) else base.copy(alpha = 0.65f),
                shape = RoundedCornerShape(24.dp),
            )
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = androidx.compose.material3.ripple(),
                onClick = onClick,
            )
            .semantics { contentDescription = padNames[padIndex] },
    )
}
