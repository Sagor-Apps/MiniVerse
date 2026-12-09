package com.miniverse.games.games.patternpulse

import androidx.compose.runtime.Immutable

enum class PulsePhase {
    READY,
    WATCHING,
    REPEATING,
    GAME_OVER,
}

@Immutable
data class PatternPulseUiState(
    val sequence: List<Int> = emptyList(),
    val inputIndex: Int = 0,
    val activePad: Int? = null,
    val phase: PulsePhase = PulsePhase.READY,
    val round: Int = 0,
    val bestRounds: Int = 0,
    val isNewBest: Boolean = false,
    val isPaused: Boolean = false,
)
