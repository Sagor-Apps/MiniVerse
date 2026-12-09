package com.miniverse.games.games.sudoku

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

enum class SudokuDifficulty(
    val key: String,
    val label: String,
    val targetGivens: Int,
) {
    EASY("easy", "Easy", 40),
    MEDIUM("medium", "Medium", 32),
    HARD("hard", "Hard", 25),
}

@Immutable
data class SudokuUiState(
    val difficulty: SudokuDifficulty = SudokuDifficulty.MEDIUM,
    val puzzle: List<Int> = List(81) { 0 },
    val solution: List<Int> = List(81) { 0 },
    val board: List<Int> = List(81) { 0 },
    val notes: List<Set<Int>> = List(81) { emptySet() },
    val conflicts: Set<Int> = emptySet(),
    val selectedIndex: Int? = null,
    val isNoteMode: Boolean = false,
    val hintsRemaining: Int = 3,
    val canUndo: Boolean = false,
    val elapsedSeconds: Int = 0,
    val bestSeconds: Int = 0,
    val isGenerating: Boolean = true,
    val isWon: Boolean = false,
    val isNewBest: Boolean = false,
    val isPaused: Boolean = false,
)

@Serializable
data class SavedSudokuState(
    val difficultyKey: String,
    val puzzle: List<Int>,
    val solution: List<Int>,
    val board: List<Int>,
    val notes: List<List<Int>>,
    val hintsRemaining: Int,
    val elapsedSeconds: Int,
)
