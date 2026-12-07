package com.miniverse.games.games.tictactoe

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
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

private val TicTacToeAccent = Color(0xFFFF5E7E)
private val MarkXColor = Color(0xFFFF5E7E)
private val MarkOColor = Color(0xFF38BDF8)

@Composable
fun TicTacToeScreen(
    viewModel: TicTacToeViewModel,
    onNavigateHome: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LifecyclePauseEffect(onPause = viewModel::pauseGame)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            GameTopBar(
                title = "Tic Tac Toe",
                accentColor = TicTacToeAccent,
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
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(
                modifier = Modifier.widthIn(max = 520.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Mode selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                ) {
                    TicTacToeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = state.mode == mode,
                            onClick = { viewModel.selectMode(mode) },
                            label = { Text(mode.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = TicTacToeAccent.copy(alpha = 0.22f),
                                selectedLabelColor = TicTacToeAccent,
                            ),
                            modifier = Modifier.testTag("ttt_mode_${mode.name}"),
                        )
                    }
                }

                // Difficulty selector when vs CPU
                if (state.mode == TicTacToeMode.VS_CPU) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    ) {
                        CpuDifficulty.entries.forEach { diff ->
                            FilterChip(
                                selected = state.difficulty == diff,
                                onClick = { viewModel.selectDifficulty(diff) },
                                label = { Text(diff.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BrandBlue.copy(alpha = 0.22f),
                                    selectedLabelColor = BrandBlue,
                                ),
                                modifier = Modifier.testTag("ttt_diff_${diff.name}"),
                            )
                        }
                    }
                }

                // Round scoreboard
                ScoreTallyBar(state = state)

                // Turn indicator
                val turnText = when {
                    state.outcome == TicTacToeOutcome.X_WINS -> "X Wins!"
                    state.outcome == TicTacToeOutcome.O_WINS -> "O Wins!"
                    state.outcome == TicTacToeOutcome.DRAW -> "It's a Draw!"
                    state.isCpuThinking -> "Computer is thinking..."
                    state.mode == TicTacToeMode.VS_CPU && state.currentTurn == PlayerMark.X -> "Your Turn (X)"
                    else -> "Player ${state.currentTurn.symbol}'s Turn"
                }

                Text(
                    text = turnText,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (state.currentTurn == PlayerMark.X) MarkXColor else MarkOColor,
                )

                // Interactive 3x3 Board
                TicTacToeBoard(
                    board = state.board,
                    winningCells = state.winningCells,
                    onCellClick = viewModel::onCellClick,
                )
            }
        }
    }

    if (state.isPaused) {
        GamePauseDialog(
            gameTitle = "Tic Tac Toe",
            accentColor = TicTacToeAccent,
            onResume = viewModel::resumeGame,
            onRestart = viewModel::restartSession,
            onHome = onNavigateHome,
        )
    }

    val outcome = state.outcome
    if (outcome != null && !state.isPaused) {
        val resultTitle = when (outcome) {
            TicTacToeOutcome.X_WINS -> if (state.mode == TicTacToeMode.VS_CPU) "You Win!" else "Player X Wins!"
            TicTacToeOutcome.O_WINS -> if (state.mode == TicTacToeMode.VS_CPU) "CPU Wins!" else "Player O Wins!"
            TicTacToeOutcome.DRAW -> "Draw Match!"
        }
        val subtitle = when (outcome) {
            TicTacToeOutcome.X_WINS -> "Sharp strategy on the grid."
            TicTacToeOutcome.O_WINS -> if (state.mode == TicTacToeMode.VS_CPU) "The AI found a winning line." else "Player O takes the round."
            TicTacToeOutcome.DRAW -> "Neither side gave an inch."
        }
        GameResultDialog(
            title = resultTitle,
            subtitle = subtitle,
            scoreLabel = "Session Wins",
            scoreValue = state.player1Wins.toString(),
            bestLabel = "Best Wins",
            bestValue = state.bestWinScore.toString(),
            isNewBest = state.isNewBest,
            accentColor = TicTacToeAccent,
            primaryActionLabel = "Next Round",
            onPrimaryAction = viewModel::playNextRound,
            secondaryActionLabel = "Reset Tally",
            onSecondaryAction = viewModel::restartSession,
            onHome = onNavigateHome,
        )
    }
}

@Composable
private fun ScoreTallyBar(state: TicTacToeUiState) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            TallyColumn(
                label = if (state.mode == TicTacToeMode.VS_CPU) "YOU (X)" else "P1 (X)",
                value = state.player1Wins,
                color = MarkXColor,
            )
            TallyColumn(
                label = "DRAWS",
                value = state.draws,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            TallyColumn(
                label = if (state.mode == TicTacToeMode.VS_CPU) "CPU (O)" else "P2 (O)",
                value = state.player2OrCpuWins,
                color = MarkOColor,
            )
        }
    }
}

@Composable
private fun TallyColumn(label: String, value: Int, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = color,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun TicTacToeBoard(
    board: List<PlayerMark?>,
    winningCells: List<Int>,
    onCellClick: (Int) -> Unit,
) {
    val strikeProgress = remember { Animatable(0f) }

    LaunchedEffect(winningCells) {
        if (winningCells.size == 3) {
            strikeProgress.snapTo(0f)
            strikeProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
            )
        } else {
            strikeProgress.snapTo(0f)
        }
    }

    val surfaceColor = MaterialTheme.colorScheme.surface
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = surfaceColor,
        tonalElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .border(
                width = 1.dp,
                color = TicTacToeAccent.copy(alpha = 0.25f),
                shape = RoundedCornerShape(28.dp),
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
        ) {
            // 3x3 interactive tap targets
            Column(modifier = Modifier.fillMaxSize()) {
                for (row in 0 until 3) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                    ) {
                        for (col in 0 until 3) {
                            val index = row * 3 + col
                            val mark = board[index]
                            val isWinningCell = index in winningCells

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        if (isWinningCell) {
                                            TicTacToeAccent.copy(alpha = 0.12f)
                                        } else {
                                            Color.Transparent
                                        }
                                    )
                                    .clickable(enabled = mark == null) { onCellClick(index) }
                                    .semantics {
                                        contentDescription = "Cell ${row + 1}, ${col + 1}: ${mark?.symbol ?: "empty"}"
                                    }
                                    .testTag("ttt_cell_$index"),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (mark != null) {
                                    AnimatedMarkCanvas(
                                        mark = mark,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(16.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Grid lines + animated winning strike-through overlay
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val thirdW = w / 3f
                val thirdH = h / 3f

                drawLine(gridColor, Offset(thirdW, 8f), Offset(thirdW, h - 8f), strokeWidth = 5f, cap = StrokeCap.Round)
                drawLine(gridColor, Offset(thirdW * 2f, 8f), Offset(thirdW * 2f, h - 8f), strokeWidth = 5f, cap = StrokeCap.Round)
                drawLine(gridColor, Offset(8f, thirdH), Offset(w - 8f, thirdH), strokeWidth = 5f, cap = StrokeCap.Round)
                drawLine(gridColor, Offset(8f, thirdH * 2f), Offset(w - 8f, thirdH * 2f), strokeWidth = 5f, cap = StrokeCap.Round)

                if (winningCells.size == 3 && strikeProgress.value > 0f) {
                    val startIdx = winningCells.first()
                    val endIdx = winningCells.last()
                    val startCenter = Offset(
                        x = (startIdx % 3 + 0.5f) * thirdW,
                        y = (startIdx / 3 + 0.5f) * thirdH,
                    )
                    val endCenter = Offset(
                        x = (endIdx % 3 + 0.5f) * thirdW,
                        y = (endIdx / 3 + 0.5f) * thirdH,
                    )
                    val currentEnd = Offset(
                        x = startCenter.x + (endCenter.x - startCenter.x) * strikeProgress.value,
                        y = startCenter.y + (endCenter.y - startCenter.y) * strikeProgress.value,
                    )
                    drawLine(
                        brush = Brush.linearGradient(listOf(MarkXColor, Color(0xFFFFD166))),
                        start = startCenter,
                        end = currentEnd,
                        strokeWidth = 14f,
                        cap = StrokeCap.Round,
                    )
                }
            }
        }
    }
}

@Composable
private fun AnimatedMarkCanvas(
    mark: PlayerMark,
    modifier: Modifier = Modifier,
) {
    val progress = remember { Animatable(0f) }

    LaunchedEffect(mark) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
        )
    }

    Canvas(modifier = modifier) {
        val p = progress.value
        val strokeWidth = size.minDimension * 0.14f

        if (mark == PlayerMark.X) {
            val firstLine = (p * 2f).coerceIn(0f, 1f)
            val secondLine = ((p - 0.5f) * 2f).coerceIn(0f, 1f)

            drawLine(
                color = MarkXColor,
                start = Offset(0f, 0f),
                end = Offset(size.width * firstLine, size.height * firstLine),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round,
            )
            if (secondLine > 0f) {
                drawLine(
                    color = MarkXColor,
                    start = Offset(size.width, 0f),
                    end = Offset(
                        size.width - size.width * secondLine,
                        size.height * secondLine,
                    ),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round,
                )
            }
        } else {
            drawArc(
                color = MarkOColor,
                startAngle = -90f,
                sweepAngle = 360f * p,
                useCenter = false,
                topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f),
                size = Size(size.width - strokeWidth, size.height - strokeWidth),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )
        }
    }
}
