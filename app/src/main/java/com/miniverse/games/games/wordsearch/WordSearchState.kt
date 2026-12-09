package com.miniverse.games.games.wordsearch

import androidx.compose.runtime.Immutable

enum class WordLanguage(val key: String, val label: String) {
    ENGLISH("en", "English"),
    BANGLA("bn", "বাংলা"),
}

enum class WordSearchSize(
    val key: String,
    val label: String,
    val gridSize: Int,
    val targetWords: Int,
) {
    SIZE_8("8x8", "8×8", 8, 6),
    SIZE_10("10x10", "10×10", 10, 8),
    SIZE_12("12x12", "12×12", 12, 10),
}

@Immutable
data class GridCell(
    val row: Int,
    val col: Int,
)

@Immutable
data class WordEntry(
    val word: String,
    val theme: String,
)

@Immutable
data class PlacedWord(
    val word: String,
    val theme: String,
    val tokens: List<String>,
    val cells: List<GridCell>,
    val found: Boolean = false,
    val colorIndex: Int = 0,
)

@Immutable
data class WordSearchPuzzle(
    val language: WordLanguage,
    val size: WordSearchSize,
    val themeName: String,
    val grid: List<String>,
    val words: List<PlacedWord>,
)

@Immutable
data class WordSearchUiState(
    val language: WordLanguage = WordLanguage.ENGLISH,
    val size: WordSearchSize = WordSearchSize.SIZE_8,
    val themeName: String = "",
    val grid: List<String> = emptyList(),
    val words: List<PlacedWord> = emptyList(),
    val selectedCells: List<GridCell> = emptyList(),
    val elapsedSeconds: Int = 0,
    val bestSeconds: Int = 0,
    val isPaused: Boolean = false,
    val isWon: Boolean = false,
    val isNewBest: Boolean = false,
) {
    val foundCount: Int get() = words.count { it.found }
    val totalWords: Int get() = words.size
}
