package com.miniverse.games.games.game2048

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

enum class MoveDirection {
    UP,
    DOWN,
    LEFT,
    RIGHT,
}

@Immutable
data class Tile2048(
    val id: Long,
    val value: Int,
    val row: Int,
    val col: Int,
    val isNew: Boolean = false,
    val isMerged: Boolean = false,
)

@Immutable
data class Game2048UiState(
    val board: List<Int> = List(16) { 0 },
    val tiles: List<Tile2048> = emptyList(),
    val score: Int = 0,
    val bestScore: Int = 0,
    val canUndo: Boolean = false,
    val showWinDialog: Boolean = false,
    val hasWonBefore: Boolean = false,
    val isGameOver: Boolean = false,
    val isNewBest: Boolean = false,
    val isPaused: Boolean = false,
)

@Serializable
data class Saved2048State(
    val board: List<Int>,
    val score: Int,
    val previousBoard: List<Int>? = null,
    val previousScore: Int? = null,
    val hasWonBefore: Boolean = false,
)
