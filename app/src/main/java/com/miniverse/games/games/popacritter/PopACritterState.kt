package com.miniverse.games.games.popacritter

import androidx.compose.runtime.Immutable

enum class CritterKind {
    FRIENDLY,
    GOLDEN,
    PENALTY,
}

@Immutable
data class CritterSlot(
    val index: Int,
    val activeKind: CritterKind? = null,
    val remainingSec: Float = 0f,
    val totalSec: Float = 1f,
    val hitFlashSec: Float = 0f,
) {
    val isVisible: Boolean get() = activeKind != null && remainingSec > 0f
}

@Immutable
data class PopACritterUiState(
    val slots: List<CritterSlot> = List(9) { CritterSlot(index = it) },
    val score: Int = 0,
    val bestScore: Int = 0,
    val combo: Int = 0,
    val multiplier: Int = 1,
    val timeRemainingSec: Float = 45f,
    val spawnCooldownSec: Float = 0.35f,
    val isGameOver: Boolean = false,
    val isNewBest: Boolean = false,
    val isPaused: Boolean = false,
)
