package com.miniverse.games.core.model

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark"),
}

data class AppSettings(
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val snakeWrapWalls: Boolean = false,
    val snakeShowDpad: Boolean = false,
)

data class GameStatSummary(
    val gameId: String,
    val bestScore: Int = 0,
    val gamesPlayed: Int = 0,
    val totalPlayTimeMillis: Long = 0L,
)
