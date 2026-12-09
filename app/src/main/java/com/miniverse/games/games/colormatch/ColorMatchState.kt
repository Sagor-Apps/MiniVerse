package com.miniverse.games.games.colormatch

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

enum class NamedColor(val label: String, val color: Color) {
    RED("RED", Color(0xFFEF4444)),
    BLUE("BLUE", Color(0xFF3B82F6)),
    GREEN("GREEN", Color(0xFF10B981)),
    YELLOW("YELLOW", Color(0xFFFACC15)),
    PURPLE("PURPLE", Color(0xFFA855F7)),
    CYAN("CYAN", Color(0xFF22D3EE)),
}

@Immutable
data class ColorPrompt(
    val word: NamedColor,
    val ink: NamedColor,
) {
    val isMatch: Boolean get() = word == ink
}

@Immutable
data class ColorMatchUiState(
    val prompt: ColorPrompt = ColorPrompt(NamedColor.BLUE, NamedColor.BLUE),
    val score: Int = 0,
    val bestScore: Int = 0,
    val streak: Int = 0,
    val timeRemainingSec: Float = 3.2f,
    val maxTimeSec: Float = 3.2f,
    val endReason: String = "",
    val isGameOver: Boolean = false,
    val isNewBest: Boolean = false,
    val isPaused: Boolean = false,
)
