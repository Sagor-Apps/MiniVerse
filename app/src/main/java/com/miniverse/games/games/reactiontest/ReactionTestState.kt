package com.miniverse.games.games.reactiontest

import androidx.compose.runtime.Immutable

enum class ReactionPhase {
    IDLE,
    WAITING,
    GO,
    TOO_EARLY,
    ATTEMPT_RESULT,
    ROUND_COMPLETE,
}

@Immutable
data class ReactionTestUiState(
    val phase: ReactionPhase = ReactionPhase.IDLE,
    val attemptsMs: List<Int> = emptyList(),
    val totalAttempts: Int = 5,
    val lastAttemptMs: Int = 0,
    val averageMs: Int = 0,
    val bestAverageMs: Int = 0,
    val isNewBest: Boolean = false,
    val isPaused: Boolean = false,
) {
    val currentAttemptNumber: Int get() = (attemptsMs.size + 1).coerceAtMost(totalAttempts)
}
