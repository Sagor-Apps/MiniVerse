package com.miniverse.games.games.mathquiz

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.miniverse.games.core.theme.ErrorRose
import com.miniverse.games.core.ui.GamePauseDialog
import com.miniverse.games.core.ui.GameResultDialog
import com.miniverse.games.core.ui.GameTopBar
import com.miniverse.games.core.ui.LifecyclePauseEffect
import kotlin.math.ceil

private val MathAccent = Color(0xFFFBBF24)

@Composable
fun MathQuizScreen(
    viewModel: MathQuizViewModel,
    onNavigateHome: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LifecyclePauseEffect(onPause = viewModel::pauseGame)

    LaunchedEffect(state.isPaused, state.isGameOver, state.mode) {
        if (state.isPaused || state.isGameOver || state.mode != MathQuizMode.RUSH_60S) return@LaunchedEffect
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
                title = "Math Quiz",
                accentColor = MathAccent,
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
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier.widthIn(max = 520.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                ) {
                    MathQuizMode.entries.forEach { mode ->
                        FilterChip(
                            selected = state.mode == mode,
                            onClick = { viewModel.selectMode(mode) },
                            label = { Text(mode.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MathAccent.copy(alpha = 0.22f),
                                selectedLabelColor = MathAccent,
                            ),
                            modifier = Modifier.testTag("math_mode_${mode.key}"),
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (state.mode == MathQuizMode.RUSH_60S) {
                        Text(
                            text = "${ceil(state.timeRemainingSec).toInt()}s left",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (state.timeRemainingSec <= 10f) ErrorRose else MathAccent,
                        )
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            repeat(state.lives) {
                                Icon(
                                    imageVector = Icons.Rounded.Favorite,
                                    contentDescription = "Life",
                                    tint = ErrorRose,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }

                    Text(
                        text = "Streak ${state.streak}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MathAccent,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(MathAccent.copy(alpha = 0.16f))
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                    )
                }

                if (state.mode == MathQuizMode.RUSH_60S) {
                    LinearProgressIndicator(
                        progress = { (state.timeRemainingSec / MathQuizLogic.RUSH_DURATION_SEC).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(50)),
                        color = if (state.timeRemainingSec <= 10f) ErrorRose else MathAccent,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp,
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .height(175.dp)
                    .border(
                        width = 1.5.dp,
                        color = MathAccent.copy(alpha = 0.30f),
                        shape = RoundedCornerShape(28.dp),
                    ),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "${state.question.expression} = ?",
                        fontSize = 38.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val options = state.question.options
                for (row in 0 until 2) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        for (col in 0 until 2) {
                            val idx = row * 2 + col
                            val value = options[idx]
                            Button(
                                onClick = { viewModel.submitOption(value) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(68.dp)
                                    .testTag("math_option_$idx"),
                                shape = RoundedCornerShape(20.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                ),
                            ) {
                                Text(
                                    text = value.toString(),
                                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (state.isPaused) {
        GamePauseDialog(
            gameTitle = "Math Quiz",
            accentColor = MathAccent,
            onResume = viewModel::resumeGame,
            onRestart = viewModel::restart,
            onHome = onNavigateHome,
        )
    }

    if (state.isGameOver && !state.isPaused) {
        GameResultDialog(
            title = if (state.mode == MathQuizMode.RUSH_60S) "Time's Up!" else "Out of Lives!",
            subtitle = "Mode: ${state.mode.label}",
            scoreLabel = "Score",
            scoreValue = state.score.toString(),
            bestLabel = "Best",
            bestValue = state.bestScore.toString(),
            isNewBest = state.isNewBest,
            accentColor = MathAccent,
            onPrimaryAction = viewModel::restart,
            onHome = onNavigateHome,
        )
    }
}
