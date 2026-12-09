package com.miniverse.games.games.colormatch

import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.miniverse.games.core.theme.ErrorRose
import com.miniverse.games.core.theme.SuccessGreen
import com.miniverse.games.core.ui.GamePauseDialog
import com.miniverse.games.core.ui.GameResultDialog
import com.miniverse.games.core.ui.GameTopBar
import com.miniverse.games.core.ui.LifecyclePauseEffect

private val ColorMatchAccent = Color(0xFFEC4899)

@Composable
fun ColorMatchScreen(
    viewModel: ColorMatchViewModel,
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
                title = "Color Match",
                accentColor = ColorMatchAccent,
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
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier.widthIn(max = 520.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val progress = (state.timeRemainingSec / state.maxTimeSec).coerceIn(0f, 1f)
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(50)),
                    color = if (progress < 0.3f) ErrorRose else ColorMatchAccent,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                )

                Text(
                    text = "Does the word's meaning match its ink color?",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp,
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .height(220.dp)
                    .border(
                        width = 1.5.dp,
                        color = ColorMatchAccent.copy(alpha = 0.28f),
                        shape = RoundedCornerShape(28.dp),
                    ),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = state.prompt.word.label,
                        fontSize = 48.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = state.prompt.ink.color,
                        letterSpacing = 2.sp,
                    )
                }
            }

            Row(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Button(
                    onClick = { viewModel.submitAnswer(false) },
                    modifier = Modifier
                        .weight(1f)
                        .height(68.dp)
                        .testTag("color_match_no"),
                    shape = RoundedCornerShape(22.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRose),
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("NO", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                }

                Button(
                    onClick = { viewModel.submitAnswer(true) },
                    modifier = Modifier
                        .weight(1f)
                        .height(68.dp)
                        .testTag("color_match_yes"),
                    shape = RoundedCornerShape(22.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("YES", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                }
            }
        }
    }

    if (state.isPaused) {
        GamePauseDialog(
            gameTitle = "Color Match",
            accentColor = ColorMatchAccent,
            onResume = viewModel::resumeGame,
            onRestart = viewModel::restart,
            onHome = onNavigateHome,
        )
    }

    if (state.isGameOver && !state.isPaused) {
        GameResultDialog(
            title = state.endReason.ifEmpty { "Game Over" },
            subtitle = "Sharp focus on ink vs meaning.",
            scoreLabel = "Score",
            scoreValue = state.score.toString(),
            bestLabel = "Best",
            bestValue = state.bestScore.toString(),
            isNewBest = state.isNewBest,
            accentColor = ColorMatchAccent,
            onPrimaryAction = viewModel::restart,
            onHome = onNavigateHome,
        )
    }
}
