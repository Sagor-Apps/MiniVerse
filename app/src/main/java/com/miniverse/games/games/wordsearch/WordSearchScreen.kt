package com.miniverse.games.games.wordsearch

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.miniverse.games.core.ui.GamePauseDialog
import com.miniverse.games.core.ui.GameResultDialog
import com.miniverse.games.core.ui.GameTopBar
import com.miniverse.games.core.ui.LifecyclePauseEffect
import java.util.Locale

private val WordSearchAccent = Color(0xFFA855F7)

private val WordHighlightColors = listOf(
    Color(0xFFA855F7),
    Color(0xFF14B8A6),
    Color(0xFF3B82F6),
    Color(0xFFF59E0B),
    Color(0xFFEC4899),
    Color(0xFF22C55E),
    Color(0xFFF97316),
    Color(0xFF06B6D4),
    Color(0xFF6366F1),
    Color(0xFFEAB308),
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WordSearchScreen(
    viewModel: WordSearchViewModel,
    onNavigateHome: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val banglaFontFamily = remember { FontFamily(Font(R.font.noto_sans_bengali)) }
    val activeFontFamily = if (state.language == WordLanguage.BANGLA) banglaFontFamily else null

    LifecyclePauseEffect(onPause = viewModel::pauseGame)

    val bestText = if (state.bestSeconds == 0) "--" else formatSeconds(state.bestSeconds)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            GameTopBar(
                title = "Word Search",
                accentColor = WordSearchAccent,
                scoreLabel = "Found",
                scoreValue = "${state.foundCount}/${state.totalWords}",
                bestLabel = "Best ${state.size.label}",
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
                modifier = Modifier.widthIn(max = 560.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Language + Grid size controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        WordLanguage.entries.forEach { lang ->
                            FilterChip(
                                selected = state.language == lang,
                                onClick = { viewModel.selectLanguage(lang) },
                                label = {
                                    Text(
                                        text = lang.label,
                                        fontFamily = if (lang == WordLanguage.BANGLA) banglaFontFamily else null,
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = WordSearchAccent.copy(alpha = 0.22f),
                                    selectedLabelColor = WordSearchAccent,
                                ),
                                modifier = Modifier.testTag("wordsearch_lang_${lang.key}"),
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        WordSearchSize.entries.forEach { sizeOption ->
                            FilterChip(
                                selected = state.size == sizeOption,
                                onClick = { viewModel.selectSize(sizeOption) },
                                label = { Text(sizeOption.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = WordSearchAccent.copy(alpha = 0.22f),
                                    selectedLabelColor = WordSearchAccent,
                                ),
                                modifier = Modifier.testTag("wordsearch_size_${sizeOption.key}"),
                            )
                        }
                    }
                }

                // Theme & Timer pill bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = WordSearchAccent.copy(alpha = 0.14f),
                    ) {
                        Text(
                            text = "Theme: ${state.themeName}",
                            style = MaterialTheme.typography.labelLarge,
                            fontFamily = activeFontFamily,
                            color = WordSearchAccent,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }

                    Text(
                        text = formatSeconds(state.elapsedSeconds),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                // Interactive Grid
                WordSearchGrid(
                    state = state,
                    fontFamily = activeFontFamily,
                    onUpdateSelection = viewModel::updateSelection,
                    onCommitSelection = viewModel::commitSelection,
                )

                // Word list chips
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    state.words.forEach { word ->
                        val chipColor = WordHighlightColors[word.colorIndex % WordHighlightColors.size]
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (word.found) {
                                chipColor.copy(alpha = 0.22f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                            },
                            modifier = Modifier
                                .border(
                                    width = 1.dp,
                                    color = if (word.found) chipColor.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                                    shape = RoundedCornerShape(12.dp),
                                )
                                .testTag("wordsearch_word_${word.word}"),
                        ) {
                            Text(
                                text = word.word,
                                fontFamily = activeFontFamily,
                                fontSize = if (state.language == WordLanguage.BANGLA) 15.sp else 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                textDecoration = if (word.found) TextDecoration.LineThrough else TextDecoration.None,
                                color = if (word.found) chipColor else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            )
                        }
                    }
                }
            }
        }
    }

    if (state.isPaused) {
        GamePauseDialog(
            gameTitle = "Word Search",
            accentColor = WordSearchAccent,
            onResume = viewModel::resumeGame,
            onRestart = viewModel::restart,
            onHome = onNavigateHome,
        )
    }

    if (state.isWon && !state.isPaused) {
        GameResultDialog(
            title = "All Words Found!",
            subtitle = "${state.language.label} · ${state.size.label} (${state.themeName})",
            scoreLabel = "Time",
            scoreValue = formatSeconds(state.elapsedSeconds),
            bestLabel = "Best Time",
            bestValue = if (state.bestSeconds == 0) formatSeconds(state.elapsedSeconds) else formatSeconds(state.bestSeconds),
            isNewBest = state.isNewBest,
            accentColor = WordSearchAccent,
            onPrimaryAction = viewModel::restart,
            onHome = onNavigateHome,
        )
    }
}

@Composable
private fun WordSearchGrid(
    state: WordSearchUiState,
    fontFamily: FontFamily?,
    onUpdateSelection: (List<GridCell>) -> Unit,
    onCommitSelection: () -> Unit,
) {
    val gridSize = state.size.gridSize
    var boardPx by remember { mutableStateOf(IntSize.Zero) }
    val currentGridSize by rememberUpdatedState(gridSize)
    var dragStartCell by remember { mutableStateOf<GridCell?>(null) }

    val selectedSet = remember(state.selectedCells) { state.selectedCells.toHashSet() }
    val foundCellColors = remember(state.words) {
        buildMap {
            state.words.filter { it.found }.forEach { placed ->
                val color = WordHighlightColors[placed.colorIndex % WordHighlightColors.size]
                placed.cells.forEach { cell ->
                    put(cell, color)
                }
            }
        }
    }

    val cellTextSize = when {
        state.language == WordLanguage.BANGLA && gridSize == 8 -> 17.sp
        state.language == WordLanguage.BANGLA && gridSize == 10 -> 14.sp
        state.language == WordLanguage.BANGLA -> 12.sp
        gridSize == 8 -> 19.sp
        gridSize == 10 -> 16.sp
        else -> 13.sp
    }

    fun pointToCell(offset: Offset, n: Int, sizePx: IntSize): GridCell? {
        if (sizePx.width <= 0 || sizePx.height <= 0 || n <= 0) return null
        val cellW = sizePx.width.toFloat() / n
        val cellH = sizePx.height.toFloat() / n
        val col = (offset.x / cellW).toInt().coerceIn(0, n - 1)
        val row = (offset.y / cellH).toInt().coerceIn(0, n - 1)
        return GridCell(row, col)
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(22.dp))
            .border(
                width = 1.5.dp,
                color = WordSearchAccent.copy(alpha = 0.45f),
                shape = RoundedCornerShape(22.dp),
            )
            .onSizeChanged { boardPx = it }
            .pointerInput(gridSize, state.isPaused, state.isWon) {
                detectTapGestures(
                    onTap = {
                        dragStartCell = null
                        onUpdateSelection(emptyList())
                    }
                )
            }
            .pointerInput(gridSize, state.isPaused, state.isWon) {
                detectDragGestures(
                    onDragStart = { offset ->
                        val start = pointToCell(offset, currentGridSize, boardPx)
                        dragStartCell = start
                        if (start != null) {
                            onUpdateSelection(listOf(start))
                        }
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        val start = dragStartCell ?: return@detectDragGestures
                        val current = pointToCell(change.position, currentGridSize, boardPx)
                            ?: return@detectDragGestures
                        onUpdateSelection(
                            WordSearchLogic.traceLineCells(start, current, currentGridSize)
                        )
                    },
                    onDragEnd = {
                        dragStartCell = null
                        onCommitSelection()
                    },
                    onDragCancel = {
                        dragStartCell = null
                        onUpdateSelection(emptyList())
                    },
                )
            }
            .testTag("wordsearch_grid"),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Pill highlight bars behind found words and current drag selection
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cellW = size.width / gridSize
                val cellH = size.height / gridSize
                val strokeWidth = minOf(cellW, cellH) * 0.72f

                state.words.forEach { word ->
                    if (word.found && word.cells.isNotEmpty()) {
                        val first = word.cells.first()
                        val last = word.cells.last()
                        val color = WordHighlightColors[word.colorIndex % WordHighlightColors.size]
                        drawLine(
                            color = color.copy(alpha = 0.28f),
                            start = Offset((first.col + 0.5f) * cellW, (first.row + 0.5f) * cellH),
                            end = Offset((last.col + 0.5f) * cellW, (last.row + 0.5f) * cellH),
                            strokeWidth = strokeWidth,
                            cap = StrokeCap.Round,
                        )
                    }
                }

                if (state.selectedCells.isNotEmpty()) {
                    val first = state.selectedCells.first()
                    val last = state.selectedCells.last()
                    drawLine(
                        color = WordSearchAccent.copy(alpha = 0.38f),
                        start = Offset((first.col + 0.5f) * cellW, (first.row + 0.5f) * cellH),
                        end = Offset((last.col + 0.5f) * cellW, (last.row + 0.5f) * cellH),
                        strokeWidth = strokeWidth,
                        cap = StrokeCap.Round,
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp),
            ) {
                for (r in 0 until gridSize) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                    ) {
                        for (c in 0 until gridSize) {
                            val idx = r * gridSize + c
                            val token = state.grid.getOrNull(idx).orEmpty()
                            val cell = GridCell(r, c)
                            val isSelected = cell in selectedSet
                            val foundColor = foundCellColors[cell]

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .background(Color.Transparent),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = token,
                                    fontFamily = fontFamily,
                                    fontSize = cellTextSize,
                                    fontWeight = if (isSelected || foundColor != null) {
                                        FontWeight.ExtraBold
                                    } else {
                                        FontWeight.SemiBold
                                    },
                                    color = when {
                                        isSelected -> WordSearchAccent
                                        foundColor != null -> foundColor
                                        else -> MaterialTheme.colorScheme.onSurface
                                    },
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatSeconds(totalSeconds: Int): String {
    val mins = totalSeconds / 60
    val secs = totalSeconds % 60
    return String.format(Locale.US, "%02d:%02d", mins, secs)
}
