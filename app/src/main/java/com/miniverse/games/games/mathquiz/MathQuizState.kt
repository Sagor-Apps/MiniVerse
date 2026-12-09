package com.miniverse.games.games.mathquiz

import androidx.compose.runtime.Immutable

enum class MathQuizMode(val key: String, val label: String) {
    RUSH_60S("rush", "60s Rush"),
    ENDLESS("endless", "Endless (3 Lives)"),
}

@Immutable
data class MathQuestion(
    val expression: String,
    val correctAnswer: Int,
    val options: List<Int>,
)

@Immutable
data class MathQuizUiState(
    val mode: MathQuizMode = MathQuizMode.RUSH_60S,
    val question: MathQuestion = MathQuizLogic.generateQuestion(0),
    val score: Int = 0,
    val bestScore: Int = 0,
    val streak: Int = 0,
    val lives: Int = 3,
    val timeRemainingSec: Float = 60f,
    val isGameOver: Boolean = false,
    val isNewBest: Boolean = false,
    val isPaused: Boolean = false,
)
