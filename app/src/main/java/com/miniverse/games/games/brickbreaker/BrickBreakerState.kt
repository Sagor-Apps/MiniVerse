package com.miniverse.games.games.brickbreaker

import androidx.compose.runtime.Immutable

enum class PowerUpType(val label: String) {
    WIDE_PADDLE("W"),
    SLOW_BALL("S"),
    EXTRA_LIFE("+1"),
}

@Immutable
data class Brick(
    val id: Int,
    val row: Int,
    val col: Int,
    val left: Float,
    val top: Float,
    val width: Float,
    val height: Float,
    val hitPoints: Int,
    val maxHitPoints: Int,
    val colorIndex: Int,
)

@Immutable
data class FallingPowerUp(
    val id: Int,
    val type: PowerUpType,
    val x: Float,
    val y: Float,
    val radius: Float = 0.025f,
)

@Immutable
data class BrickBreakerUiState(
    val level: Int = 1,
    val totalLevels: Int = 5,
    val score: Int = 0,
    val bestScore: Int = 0,
    val lives: Int = 3,
    val paddleX: Float = 0.5f,
    val paddleWidth: Float = 0.24f,
    val paddleY: Float = 0.90f,
    val ballX: Float = 0.5f,
    val ballY: Float = 0.875f,
    val ballVx: Float = 0.42f,
    val ballVy: Float = -0.68f,
    val ballRadius: Float = 0.018f,
    val ballLaunched: Boolean = false,
    val bricks: List<Brick> = emptyList(),
    val powerUps: List<FallingPowerUp> = emptyList(),
    val widePaddleRemainingSec: Float = 0f,
    val slowBallRemainingSec: Float = 0f,
    val isVictory: Boolean = false,
    val isGameOver: Boolean = false,
    val isNewBest: Boolean = false,
    val isPaused: Boolean = false,
)
