package com.miniverse.games.games.memorymatch

import androidx.compose.runtime.Immutable

enum class MemoryDifficulty(
    val key: String,
    val label: String,
    val columns: Int,
    val rows: Int,
) {
    GRID_4X3("4x3", "4×3", columns = 4, rows = 3),
    GRID_4X4("4x4", "4×4", columns = 4, rows = 4),
    GRID_5X4("5x4", "5×4", columns = 4, rows = 5);

    val pairCount: Int get() = (columns * rows) / 2
}

@Immutable
data class MemoryCard(
    val id: Int,
    val symbolId: Int,
    val isFaceUp: Boolean = false,
    val isMatched: Boolean = false,
)

@Immutable
data class MemoryMatchUiState(
    val difficulty: MemoryDifficulty = MemoryDifficulty.GRID_4X4,
    val cards: List<MemoryCard> = emptyList(),
    val selectedIndices: List<Int> = emptyList(),
    val isCheckingPair: Boolean = false,
    val moves: Int = 0,
    val matchedPairs: Int = 0,
    val elapsedSeconds: Int = 0,
    val bestMoves: Int = 0,
    val isWon: Boolean = false,
    val isNewBest: Boolean = false,
    val isPaused: Boolean = false,
)
