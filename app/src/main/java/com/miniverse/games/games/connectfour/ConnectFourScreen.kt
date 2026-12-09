package com.miniverse.games.games.connectfour

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOutBounce
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.miniverse.games.core.theme.BrandBlue
import com.miniverse.games.core.ui.GamePauseDialog
import com.miniverse.games.core.ui.GameResultDialog
import com.miniverse.games.core.ui.GameTopBar
import com.miniverse.games.core.ui.LifecyclePauseEffect

private val ConnectAccent = Color(0xFFEF4444)
private val RedDiscColor = Color(0xFFEF4444)
private val YellowDiscColor = Color(0xFFFACC15)
private val BoardBlueColor = Color(0xFF1E3A8A)

@Composable
fun ConnectFourScreen(
    viewModel: ConnectFourViewModel,
    onNavigateHome: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LifecyclePauseEffect(onPause = viewModel::pauseGame)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            GameTopBar(
                title = "Connect Four",
                accentColor = ConnectAccent,
                scoreLabel = "Wins",
                scoreValue = state.player1Wins.toString(),
                bestLabel = "Best",
                bestValue = state.bestWinScore.toString(),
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier.widthIn(max = 560.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                ) {
                    ConnectFourMode.entries.forEach { mode ->
                        FilterChip(
                            selected = state.mode == mode,
                            onClick = { viewModel.selectMode(mode) },
                            label = { Text(mode.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ConnectAccent.copy(alpha = 0.22f),
                                selectedLabelColor = ConnectAccent,
                            ),
                            modifier = Modifier.testTag("c4_mode_${mode.name}"),
                        )
                    }
                }

                if (state.mode == ConnectFourMode.VS_CPU) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    ) {
                        ConnectFourDifficulty.entries.forEach { diff ->
                            FilterChip(
                                selected = state.difficulty == diff,
                                onClick = { viewModel.selectDifficulty(diff) },
                                label = { Text(diff.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BrandBlue.copy(alpha = 0.22f),
                                    selectedLabelColor = BrandBlue,
                                ),
                                modifier = Modifier.testTag("c4_diff_${diff.name}"),
                            )
                        }
                    }
                }

                ConnectFourTallyBar(state)

                val turnLabel = when {
                    state.outcome == ConnectFourOutcome.RED_WINS -> "Red Wins!"
                    state.outcome == ConnectFourOutcome.YELLOW_WINS -> "Yellow Wins!"
                    state.outcome == ConnectFourOutcome.DRAW -> "Draw!"
                    state.isCpuThinking -> "Computer is thinking..."
                    state.mode == ConnectFourMode.VS_CPU && state.currentTurn == DiscColor.RED -> "Your Turn (Red)"
                    else -> "${state.currentTurn.label}'s Turn"
                }

                Text(
                    text = turnLabel,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (state.currentTurn == DiscColor.RED) RedDiscColor else YellowDiscColor,
                )

                ConnectFourBoard(
                    state = state,
                    onColumnClick = viewModel::onColumnClick,
                )
            }
        }
    }

    if (state.isPaused) {
        GamePauseDialog(
            gameTitle = "Connect Four",
            accentColor = ConnectAccent,
            onResume = viewModel::resumeGame,
            onRestart = viewModel::restartSession,
            onHome = onNavigateHome,
        )
    }

    val outcome = state.outcome
    if (outcome != null && !state.isPaused) {
        val title = when (outcome) {
            ConnectFourOutcome.RED_WINS -> if (state.mode == ConnectFourMode.VS_CPU) "You Win!" else "Red Wins!"
            ConnectFourOutcome.YELLOW_WINS -> if (state.mode == ConnectFourMode.VS_CPU) "CPU Wins!" else "Yellow Wins!"
            ConnectFourOutcome.DRAW -> "Board Full — Draw!"
        }
        val subtitle = when (outcome) {
            ConnectFourOutcome.RED_WINS -> "Four in a row!"
            ConnectFourOutcome.YELLOW_WINS -> if (state.mode == ConnectFourMode.VS_CPU) "The AI connected four discs." else "Yellow connected four discs."
            ConnectFourOutcome.DRAW -> "Every slot filled without a winner."
        }
        GameResultDialog(
            title = title,
            subtitle = subtitle,
            scoreLabel = "Session Wins",
            scoreValue = state.player1Wins.toString(),
            bestLabel = "Best Wins",
            bestValue = state.bestWinScore.toString(),
            isNewBest = state.isNewBest,
            accentColor = ConnectAccent,
            primaryActionLabel = "Next Round",
            onPrimaryAction = viewModel::playNextRound,
            secondaryActionLabel = "Reset Tally",
            onSecondaryAction = viewModel::restartSession,
            onHome = onNavigateHome,
        )
    }
}

@Composable
private fun ConnectFourTallyBar(state: ConnectFourUiState) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            TallyStat(
                label = if (state.mode == ConnectFourMode.VS_CPU) "YOU (RED)" else "P1 (RED)",
                value = state.player1Wins,
                color = RedDiscColor,
            )
            TallyStat(
                label = "DRAWS",
                value = state.draws,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            TallyStat(
                label = if (state.mode == ConnectFourMode.VS_CPU) "CPU (YEL)" else "P2 (YEL)",
                value = state.player2OrCpuWins,
                color = YellowDiscColor,
            )
        }
    }
}

@Composable
private fun TallyStat(label: String, value: Int, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = color)
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun ConnectFourBoard(
    state: ConnectFourUiState,
    onColumnClick: (Int) -> Unit,
) {
    val dropAnim = remember { Animatable(0f) }

    LaunchedEffect(state.lastDrop?.moveId) {
        val drop = state.lastDrop ?: return@LaunchedEffect
        dropAnim.snapTo(-0.8f)
        dropAnim.animateTo(
            targetValue = drop.row.toFloat(),
            animationSpec = tween(durationMillis = 360, easing = EaseOutBounce),
        )
    }

    val emptyHoleColor = MaterialTheme.colorScheme.background

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = BoardBlueColor,
        tonalElevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(7f / 6f)
            .border(
                width = 2.dp,
                color = BrandBlue.copy(alpha = 0.45f),
                shape = RoundedCornerShape(24.dp),
            ),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // 7 clickable column touch columns
            Row(modifier = Modifier.fillMaxSize()) {
                for (col in 0 until ConnectFourLogic.COLS) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable { onColumnClick(col) }
                            .semantics { contentDescription = "Drop disc in column ${col + 1}" }
                            .testTag("c4_col_$col"),
                    )
                }
            }

            // Discs & winning highlights
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
            ) {
                val cellW = size.width / ConnectFourLogic.COLS
                val cellH = size.height / ConnectFourLogic.ROWS
                val radius = minOf(cellW, cellH) * 0.39f
                val lastDrop = state.lastDrop

                for (r in 0 until ConnectFourLogic.ROWS) {
                    for (c in 0 until ConnectFourLogic.COLS) {
                        val idx = ConnectFourLogic.indexOf(r, c)
                        val disc = state.board[idx]
                        val cx = (c + 0.5f) * cellW
                        val cy = (r + 0.5f) * cellH

                        // Empty slot cutout
                        drawCircle(color = emptyHoleColor, radius = radius, center = Offset(cx, cy))

                        if (disc != null) {
                            val drawY = if (lastDrop != null && lastDrop.row == r && lastDrop.col == c) {
                                (dropAnim.value + 0.5f) * cellH
                            } else {
                                cy
                            }
                            val discColor = if (disc == DiscColor.RED) RedDiscColor else YellowDiscColor
                            drawCircle(color = discColor, radius = radius, center = Offset(cx, drawY))

                            if (idx in state.winningCells) {
                                drawCircle(
                                    color = Color.White,
                                    radius = radius * 0.85f,
                                    center = Offset(cx, drawY),
                                    style = Stroke(width = 6f),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
