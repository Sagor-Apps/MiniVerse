package com.miniverse.games.games.snake

import androidx.compose.runtime.Immutable

enum class SnakeDirection(val dx: Int, val dy: Int) {
    UP(0, -1),
    DOWN(0, 1),
    LEFT(-1, 0),
    RIGHT(1, 0);

    fun isOpposite(other: SnakeDirection): Boolean =
        dx + other.dx == 0 && dy + other.dy == 0
}

@Immutable
data class GridPoint(val x: Int, val y: Int)

@Immutable
data class SnakeUiState(
    val gridSize: Int = 18,
    val snake: List<GridPoint> = emptyList(),
    val previousSnake: List<GridPoint> = emptyList(),
    val food: GridPoint = GridPoint(12, 9),
    val direction: SnakeDirection = SnakeDirection.RIGHT,
    val score: Int = 0,
    val bestScore: Int = 0,
    val tickProgress: Float = 1f,
    val wrapWalls: Boolean = false,
    val showDpad: Boolean = false,
    val isGameOver: Boolean = false,
    val isNewBest: Boolean = false,
    val isPaused: Boolean = false,
)
