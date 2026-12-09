package com.miniverse.games.games.wordsearch

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WordSearchLogicTest {

    @Test
    fun wordBanksContainAtLeast150WordsInEnglishAndBangla() {
        assertTrue(
            "Expected >= 150 English words, got ${WordSearchBank.englishWords.size}",
            WordSearchBank.englishWords.size >= 150,
        )
        assertTrue(
            "Expected >= 150 Bangla words, got ${WordSearchBank.banglaWords.size}",
            WordSearchBank.banglaWords.size >= 150,
        )
    }

    @Test
    fun banglaTokenizerPreservesConjunctsAndVowelSigns() {
        assertEquals(listOf("স্বা", "ধী", "ন", "তা"), WordSearchLogic.splitTokens("স্বাধীনতা", WordLanguage.BANGLA))
        assertEquals(listOf("ক", "ম্পি", "উ", "টা", "র"), WordSearchLogic.splitTokens("কম্পিউটার", WordLanguage.BANGLA))
        assertEquals(listOf("র", "বী", "ন্দ্র", "না", "থ"), WordSearchLogic.splitTokens("রবীন্দ্রনাথ", WordLanguage.BANGLA))
        assertEquals(listOf("বাং", "লা", "দে", "শ"), WordSearchLogic.splitTokens("বাংলাদেশ", WordLanguage.BANGLA))
    }

    @Test
    fun allBanglaWordsFitSmallestGrid() {
        WordSearchBank.banglaWords.forEach { entry ->
            val tokens = WordSearchLogic.splitTokens(entry.word, WordLanguage.BANGLA)
            assertTrue(
                "Bangla word ${entry.word} has ${tokens.size} tokens (> 8)",
                tokens.size in 2..8,
            )
        }
    }

    @Test
    fun generatedPuzzlesPlaceAllWordsWithMatchingGridTokensInBothLanguages() {
        WordLanguage.entries.forEach { language ->
            WordSearchSize.entries.forEach { size ->
                val puzzle = WordSearchLogic.generatePuzzle(language, size, Random(50 + size.gridSize))
                assertEquals(size.gridSize * size.gridSize, puzzle.grid.size)
                assertEquals(size.targetWords, puzzle.words.size)

                puzzle.words.forEach { placed ->
                    assertEquals(placed.tokens.size, placed.cells.size)
                    placed.cells.forEachIndexed { idx, cell ->
                        val gridToken = puzzle.grid[cell.row * size.gridSize + cell.col]
                        assertEquals(placed.tokens[idx], gridToken)
                    }
                }
            }
        }
    }

    @Test
    fun traceLineSnapsDiagonalAndFindsReversedMatches() {
        val line = WordSearchLogic.traceLineCells(GridCell(0, 0), GridCell(3, 3), gridSize = 8)
        assertEquals(
            listOf(GridCell(0, 0), GridCell(1, 1), GridCell(2, 2), GridCell(3, 3)),
            line,
        )

        val placed = listOf(
            PlacedWord(
                word = "STAR",
                theme = "Space",
                tokens = listOf("S", "T", "A", "R"),
                cells = line,
                found = false,
            )
        )
        assertNotNull(WordSearchLogic.findMatchingWordIndex(line.reversed(), placed))
    }
}
