package com.miniverse.games.games.tictactoe

import androidx.compose.runtime.Immutable

enum class PlayerMark(val symbol: String) {
    X("X"),
    O("O");

    fun opponent(): PlayerMark = if (this == X) O else X
}

enum class TicTacToeMode(val label: String) {
    VS_CPU("vs Computer"),
    TWO_PLAYERS("2 Players"),
}

enum class CpuDifficulty(val label: String) {
    EASY("Easy"),
    MEDIUM("Medium"),
    HARD("Hard"),
}

enum class TicTacToeOutcome {
    X_WINS,
    O_WINS,
    DRAW,
}

@Immutable
data class TicTacToeUiState(
    val board: List<PlayerMark?> = List(9) { null },
    val currentTurn: PlayerMark = PlayerMark.X,
    val mode: TicTacToeMode = TicTacToeMode.VS_CPU,
    val difficulty: CpuDifficulty = CpuDifficulty.HARD,
    val isCpuThinking: Boolean = false,
    val winningCells: List<Int> = emptyList(),
    val outcome: TicTacToeOutcome? = null,
    val player1Wins: Int = 0,
    val player2OrCpuWins: Int = 0,
    val draws: Int = 0,
    val bestWinScore: Int = 0,
    val isNewBest: Boolean = false,
    val isPaused: Boolean = false,
)
