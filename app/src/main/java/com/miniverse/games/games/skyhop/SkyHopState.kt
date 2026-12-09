package com.miniverse.games.games.skyhop

import androidx.compose.runtime.Immutable

@Immutable
data class SkyPipe(
    val id: Int,
    val x: Float,
    val gapCenterY: Float,
    val gapHeight: Float,
    val width: Float = 0.13f,
    val passed: Boolean = false,
)

@Immutable
data class SkyHopUiState(
    val birdY: Float = 0.48f,
    val birdVelocityY: Float = 0f,
    val birdRotationDeg: Float = 0f,
    val pipes: List<SkyPipe> = emptyList(),
    val parallaxOffset: Float = 0f,
    val score: Int = 0,
    val bestScore: Int = 0,
    val isStarted: Boolean = false,
    val isGameOver: Boolean = false,
    val isNewBest: Boolean = false,
    val isPaused: Boolean = false,
)
