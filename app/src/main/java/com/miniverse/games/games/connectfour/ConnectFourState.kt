package com.miniverse.games.games.connectfour

import androidx.compose.runtime.Immutable

enum class DiscColor(val label: String) {
    RED("Red"),
    YELLOW("Yellow");

    fun opponent(): DiscColor = if (this == RED) YELLOW else RED
}

enum class ConnectFourMode(val label: String) {
    VS_CPU("vs Computer"),
    TWO_PLAYERS("2 Players"),
}

enum class ConnectFourDifficulty(val label: String) {
    EASY("Easy"),
    MEDIUM("Medium"),
    HARD("Hard"),
}

enum class ConnectFourOutcome {
    RED_WINS,
    YELLOW_WINS,
    DRAW,
}

@Immutable
data class LastMoveDrop(
    val row: Int,
    val col: Int,
    val moveId: Int,
)

@Immutable
data class ConnectFourUiState(
    val board: List<DiscColor?> = List(ConnectFourLogic.ROWS * ConnectFourLogic.COLS) { null },
    val currentTurn: DiscColor = DiscColor.RED,
    val mode: ConnectFourMode = ConnectFourMode.VS_CPU,
    val difficulty: ConnectFourDifficulty = ConnectFourDifficulty.HARD,
    val isCpuThinking: Boolean = false,
    val winningCells: Set<Int> = emptySet(),
    val outcome: ConnectFourOutcome? = null,
    val lastDrop: LastMoveDrop? = null,
    val player1Wins: Int = 0,
    val player2OrCpuWins: Int = 0,
    val draws: Int = 0,
    val bestWinScore: Int = 0,
    val isNewBest: Boolean = false,
    val isPaused: Boolean = false,
)
