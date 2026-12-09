package com.miniverse.games.games.minesweeper

import androidx.compose.runtime.Immutable

enum class MinesweeperDifficulty(
    val key: String,
    val label: String,
    val gridSize: Int,
    val mineCount: Int,
) {
    EASY("9x9", "9×9", 9, 10),
    MEDIUM("12x12", "12×12", 12, 25),
    HARD("16x16", "16×16", 16, 40),
}

@Immutable
data class MineCell(
    val index: Int,
    val hasMine: Boolean = false,
    val adjacentMines: Int = 0,
    val isRevealed: Boolean = false,
    val isFlagged: Boolean = false,
    val isTriggeredMine: Boolean = false,
)

@Immutable
data class MinesweeperUiState(
    val difficulty: MinesweeperDifficulty = MinesweeperDifficulty.EASY,
    val cells: List<MineCell> = MinesweeperLogic.createEmptyGrid(9),
    val minesPlaced: Boolean = false,
    val flagMode: Boolean = false,
    val elapsedSeconds: Int = 0,
    val bestSeconds: Int = 0,
    val isWon: Boolean = false,
    val isGameOver: Boolean = false,
    val isNewBest: Boolean = false,
    val isPaused: Boolean = false,
) {
    val flaggedCount: Int get() = cells.count { it.isFlagged }
    val remainingMines: Int get() = difficulty.mineCount - flaggedCount
}
