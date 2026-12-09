package com.miniverse.games.games.sudoku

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.miniverse.games.core.theme.ErrorRose
import com.miniverse.games.core.theme.WarningAmber
import com.miniverse.games.core.ui.GamePauseDialog
import com.miniverse.games.core.ui.GameResultDialog
import com.miniverse.games.core.ui.GameTopBar
import com.miniverse.games.core.ui.LifecyclePauseEffect
import java.util.Locale

private val SudokuAccent = Color(0xFF6366F1)

@Composable
fun SudokuScreen(
    viewModel: SudokuViewModel,
    onNavigateHome: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LifecyclePauseEffect(onPause = viewModel::pauseGame)

    val bestText = if (state.bestSeconds == 0) "--" else formatSeconds(state.bestSeconds)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            GameTopBar(
                title = "Sudoku",
                accentColor = SudokuAccent,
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
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier.widthIn(max = 540.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                ) {
                    SudokuDifficulty.entries.forEach { diff ->
                        FilterChip(
                            selected = state.difficulty == diff,
                            onClick = { viewModel.selectDifficulty(diff) },
                            label = { Text(diff.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SudokuAccent.copy(alpha = 0.22f),
                                selectedLabelColor = SudokuAccent,
                            ),
                            modifier = Modifier.testTag("sudoku_diff_${diff.key}"),
                        )
                    }
                }

                if (state.isGenerating) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = SudokuAccent)
                    }
                } else {
                    SudokuBoardGrid(
                        state = state,
                        onSelectCell = viewModel::selectCell,
                    )
                }

                // Action toolbar: Undo, Notes, Hint, Erase
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SudokuToolButton(
                        icon = Icons.AutoMirrored.Rounded.Undo,
                        label = "Undo",
                        active = false,
                        enabled = state.canUndo,
                        onClick = viewModel::undo,
                        modifier = Modifier.weight(1f),
                    )
                    SudokuToolButton(
                        icon = Icons.Rounded.Edit,
                        label = if (state.isNoteMode) "Notes ON" else "Notes",
                        active = state.isNoteMode,
                        enabled = true,
                        onClick = viewModel::toggleNoteMode,
                        modifier = Modifier.weight(1f),
                    )
                    SudokuToolButton(
                        icon = Icons.Rounded.Lightbulb,
                        label = "Hint (${state.hintsRemaining})",
                        active = false,
                        enabled = state.hintsRemaining > 0,
                        onClick = viewModel::useHint,
                        modifier = Modifier.weight(1f),
                    )
                    SudokuToolButton(
                        icon = Icons.AutoMirrored.Rounded.Backspace,
                        label = "Erase",
                        active = false,
                        enabled = state.selectedIndex != null && state.puzzle[state.selectedIndex!!] == 0,
                        onClick = { viewModel.onDigitInput(0) },
                        modifier = Modifier.weight(1f),
                    )
                }

                // Number pad 1..9
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    for (digit in 1..9) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 3.dp,
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(
                                    width = 1.dp,
                                    color = SudokuAccent.copy(alpha = 0.28f),
                                    shape = RoundedCornerShape(14.dp),
                                )
                                .clickable { viewModel.onDigitInput(digit) }
                                .testTag("sudoku_digit_$digit"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = digit.toString(),
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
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
            gameTitle = "Sudoku",
            accentColor = SudokuAccent,
            onResume = viewModel::resumeGame,
            onRestart = viewModel::restart,
            onHome = onNavigateHome,
        )
    }

    if (state.isWon && !state.isPaused) {
        GameResultDialog(
            title = "Puzzle Solved!",
            subtitle = "Completed ${state.difficulty.label} grid with clean logic.",
            scoreLabel = "Time",
            scoreValue = formatSeconds(state.elapsedSeconds),
            bestLabel = "Best Time",
            bestValue = if (state.bestSeconds == 0) formatSeconds(state.elapsedSeconds) else formatSeconds(state.bestSeconds),
            isNewBest = state.isNewBest,
            accentColor = SudokuAccent,
            onPrimaryAction = viewModel::restart,
            onHome = onNavigateHome,
        )
    }
}

@Composable
private fun SudokuBoardGrid(
    state: SudokuUiState,
    onSelectCell: (Int) -> Unit,
) {
    val selected = state.selectedIndex
    val selectedVal = selected?.let { state.board[it] } ?: 0
    val selectedRow = selected?.div(9)
    val selectedCol = selected?.rem(9)
    val selectedBox = selected?.let { (it / 9 / 3) * 3 + (it % 9 / 3) }

    val thinLine = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
    val thickLine = SudokuAccent.copy(alpha = 0.85f)

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .border(2.dp, thickLine, RoundedCornerShape(20.dp)),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                for (r in 0 until 9) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                    ) {
                        for (c in 0 until 9) {
                            val idx = r * 9 + c
                            val value = state.board[idx]
                            val isGiven = state.puzzle[idx] != 0
                            val isConflict = idx in state.conflicts
                            val isSelected = idx == selected
                            val box = (r / 3) * 3 + (c / 3)
                            val isRelated = selected != null && (r == selectedRow || c == selectedCol || box == selectedBox)
                            val isSameDigit = selectedVal != 0 && value == selectedVal

                            val bg = when {
                                isConflict -> ErrorRose.copy(alpha = 0.24f)
                                isSelected -> SudokuAccent.copy(alpha = 0.34f)
                                isSameDigit -> SudokuAccent.copy(alpha = 0.18f)
                                isRelated -> SudokuAccent.copy(alpha = 0.08f)
                                else -> Color.Transparent
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .background(bg)
                                    .clickable { onSelectCell(idx) }
                                    .testTag("sudoku_cell_$idx"),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (value != 0) {
                                    Text(
                                        text = value.toString(),
                                        fontSize = 19.sp,
                                        fontWeight = if (isGiven) FontWeight.ExtraBold else FontWeight.SemiBold,
                                        color = when {
                                            isConflict -> ErrorRose
                                            isGiven -> MaterialTheme.colorScheme.onSurface
                                            else -> SudokuAccent
                                        },
                                    )
                                } else if (state.notes[idx].isNotEmpty()) {
                                    SudokuCellNotes(notes = state.notes[idx])
                                }
                            }
                        }
                    }
                }
            }

            // Grid lines overlay (thin 1px inside, bold 2.5px at 3x3 boundaries)
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val stepW = w / 9f
                val stepH = h / 9f

                for (i in 1 until 9) {
                    val isThick = i % 3 == 0
                    val color = if (isThick) thickLine else thinLine
                    val stroke = if (isThick) 5f else 1.5f
                    drawLine(color, Offset(stepW * i, 0f), Offset(stepW * i, h), strokeWidth = stroke)
                    drawLine(color, Offset(0f, stepH * i), Offset(w, stepH * i), strokeWidth = stroke)
                }
            }
        }
    }
}

@Composable
private fun SudokuCellNotes(notes: Set<Int>) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(2.dp),
        verticalArrangement = Arrangement.SpaceEvenly,
    ) {
        for (r in 0 until 3) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                for (c in 0 until 3) {
                    val d = r * 3 + c + 1
                    Text(
                        text = if (d in notes) d.toString() else "",
                        fontSize = 8.sp,
                        lineHeight = 9.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun SudokuToolButton(
    icon: ImageVector,
    label: String,
    active: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FilledTonalButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(50.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = if (active) SudokuAccent else MaterialTheme.colorScheme.surfaceVariant,
            contentColor = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
        ),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = label, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.height(1.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1)
        }
    }
}

private fun formatSeconds(totalSeconds: Int): String {
    val mins = totalSeconds / 60
    val secs = totalSeconds % 60
    return String.format(Locale.US, "%02d:%02d", mins, secs)
}
