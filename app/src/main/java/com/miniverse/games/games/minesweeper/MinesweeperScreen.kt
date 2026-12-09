package com.miniverse.games.games.minesweeper

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Brightness7
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.miniverse.games.core.theme.SuccessGreen
import com.miniverse.games.core.theme.WarningAmber
import com.miniverse.games.core.ui.GamePauseDialog
import com.miniverse.games.core.ui.GameResultDialog
import com.miniverse.games.core.ui.GameTopBar
import com.miniverse.games.core.ui.LifecyclePauseEffect
import java.util.Locale

private val MinesweeperAccent = Color(0xFFF97316)

@Composable
fun MinesweeperScreen(
    viewModel: MinesweeperViewModel,
    onNavigateHome: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LifecyclePauseEffect(onPause = viewModel::pauseGame)

    val bestText = if (state.bestSeconds == 0) "--" else formatSeconds(state.bestSeconds)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            GameTopBar(
                title = "Minesweeper",
                accentColor = MinesweeperAccent,
                scoreLabel = "Time",
                scoreValue = formatSeconds(state.elapsedSeconds),
                bestLabel = "Best (${state.difficulty.label})",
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier.widthIn(max = 560.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                ) {
                    MinesweeperDifficulty.entries.forEach { diff ->
                        FilterChip(
                            selected = state.difficulty == diff,
                            onClick = { viewModel.selectDifficulty(diff) },
                            label = { Text(diff.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MinesweeperAccent.copy(alpha = 0.22f),
                                selectedLabelColor = MinesweeperAccent,
                            ),
                            modifier = Modifier.testTag("ms_diff_${diff.key}"),
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Mines left: ${state.remainingMines}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MinesweeperAccent,
                    )

                    FilledTonalButton(
                        onClick = viewModel::toggleFlagMode,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = if (state.flagMode) MinesweeperAccent else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (state.flagMode) Color.White else MaterialTheme.colorScheme.onSurface,
                        ),
                        modifier = Modifier.testTag("ms_flag_toggle"),
                    ) {
                        Icon(Icons.Rounded.Flag, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (state.flagMode) "Flag Mode ON" else "Dig Mode")
                    }
                }

                MinesweeperGrid(
                    size = state.difficulty.gridSize,
                    cells = state.cells,
                    onTap = viewModel::onCellTap,
                    onLongPress = viewModel::onCellLongPress,
                )

                Text(
                    text = "Tip: Long-press any tile to place or remove a flag.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }

    if (state.isPaused) {
        GamePauseDialog(
            gameTitle = "Minesweeper",
            accentColor = MinesweeperAccent,
            onResume = viewModel::resumeGame,
            onRestart = viewModel::restart,
            onHome = onNavigateHome,
        )
    }

    if ((state.isWon || state.isGameOver) && !state.isPaused) {
        GameResultDialog(
            title = if (state.isWon) "Field Cleared!" else "Boom!",
            subtitle = if (state.isWon) {
                "Cleared ${state.difficulty.label} (${state.difficulty.mineCount} mines)."
            } else {
                "You triggered a hidden mine on ${state.difficulty.label}."
            },
            scoreLabel = "Time",
            scoreValue = formatSeconds(state.elapsedSeconds),
            bestLabel = "Best Time",
            bestValue = if (state.bestSeconds == 0) "--" else formatSeconds(state.bestSeconds),
            isNewBest = state.isNewBest,
            accentColor = MinesweeperAccent,
            onPrimaryAction = viewModel::restart,
            onHome = onNavigateHome,
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MinesweeperGrid(
    size: Int,
    cells: List<MineCell>,
    onTap: (Int) -> Unit,
    onLongPress: (Int) -> Unit,
) {
    val gap = if (size >= 16) 2.dp else 3.dp
    val fontSize = when {
        size >= 16 -> 10.sp
        size >= 12 -> 13.sp
        else -> 16.sp
    }
    val iconSize = when {
        size >= 16 -> 12.dp
        size >= 12 -> 15.dp
        else -> 18.dp
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .border(1.5.dp, MinesweeperAccent.copy(alpha = 0.28f), RoundedCornerShape(20.dp)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(gap),
        ) {
            for (r in 0 until size) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(gap),
                ) {
                    for (c in 0 until size) {
                        val idx = r * size + c
                        val cell = cells[idx]
                        val bgColor by animateColorAsState(
                            targetValue = when {
                                cell.isTriggeredMine -> ErrorRose
                                cell.isRevealed && cell.hasMine -> ErrorRose.copy(alpha = 0.45f)
                                cell.isRevealed -> MaterialTheme.colorScheme.background
                                cell.isFlagged -> WarningAmber.copy(alpha = 0.22f)
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            },
                            animationSpec = tween(durationMillis = 160),
                            label = "mineCellColor",
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(if (size >= 16) 4.dp else 7.dp))
                                .background(bgColor)
                                .combinedClickable(
                                    onClick = { onTap(idx) },
                                    onLongClick = { onLongPress(idx) },
                                )
                                .testTag("ms_cell_$idx"),
                            contentAlignment = Alignment.Center,
                        ) {
                            when {
                                cell.isRevealed && cell.hasMine -> {
                                    Icon(
                                        imageVector = Icons.Rounded.Brightness7,
                                        contentDescription = "Mine",
                                        tint = Color.White,
                                        modifier = Modifier.size(iconSize),
                                    )
                                }
                                cell.isRevealed && cell.adjacentMines > 0 -> {
                                    Text(
                                        text = cell.adjacentMines.toString(),
                                        fontSize = fontSize,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = mineNumberColor(cell.adjacentMines),
                                    )
                                }
                                !cell.isRevealed && cell.isFlagged -> {
                                    Icon(
                                        imageVector = Icons.Rounded.Flag,
                                        contentDescription = "Flagged",
                                        tint = MinesweeperAccent,
                                        modifier = Modifier.size(iconSize),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun mineNumberColor(count: Int): Color = when (count) {
    1 -> Color(0xFF38BDF8)
    2 -> SuccessGreen
    3 -> ErrorRose
    4 -> Color(0xFF818CF8)
    5 -> WarningAmber
    6 -> Color(0xFF2DD4BF)
    else -> Color(0xFFEC4899)
}

private fun formatSeconds(totalSeconds: Int): String {
    val mins = totalSeconds / 60
    val secs = totalSeconds % 60
    return String.format(Locale.US, "%02d:%02d", mins, secs)
}
