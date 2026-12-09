package com.miniverse.games.games.wordsearch

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Pure Kotlin Word Search generator, Bangla orthographic syllable (akshar) tokenizer,
 * and straight/diagonal drag-selection snapping.
 */
object WordSearchLogic {

    private data class Direction(val dr: Int, val dc: Int)

    private val directions = listOf(
        Direction(0, 1),   // Right
        Direction(0, -1),  // Left
        Direction(1, 0),   // Down
        Direction(-1, 0),  // Up
        Direction(1, 1),   // Down-Right
        Direction(1, -1),  // Down-Left
        Direction(-1, 1),  // Up-Right
        Direction(-1, -1), // Up-Left
    )

    /**
     * Splits a word into grid cell tokens:
     * - English: uppercase single characters
     * - Bangla: akshars (orthographic syllable clusters keeping conjuncts + vowel signs intact)
     */
    fun splitTokens(word: String, language: WordLanguage): List<String> {
        val trimmed = word.trim()
        if (trimmed.isEmpty()) return emptyList()
        return when (language) {
            WordLanguage.ENGLISH -> trimmed.uppercase().map { it.toString() }
            WordLanguage.BANGLA -> tokenizeBanglaAkshars(trimmed)
        }
    }

    /**
     * Segments Unicode Bengali text into visual akshars so conjuncts (যুক্তাক্ষর like স্ব, ন্দ্র, ম্প)
     * and attached vowel signs (া, ি, ী, ু, ূ, ে, ো, ং, ঃ, ঁ) stay together in one grid cell.
     */
    fun tokenizeBanglaAkshars(text: String): List<String> {
        val tokens = mutableListOf<String>()
        var i = 0
        val n = text.length
        while (i < n) {
            val ch = text[i]
            if (ch.isWhitespace()) {
                i++
                continue
            }
            val sb = StringBuilder()
            sb.append(ch)
            i++

            // Optional nukta right after base consonant
            if (i < n && text[i] == '\u09BC') {
                sb.append(text[i])
                i++
            }

            // Consume conjunct chains: virama (\u09CD) + optional ZWJ/ZWNJ + consonant (+ optional nukta)
            while (i < n && text[i] == '\u09CD') {
                sb.append(text[i])
                i++
                while (i < n && (text[i] == '\u200C' || text[i] == '\u200D')) {
                    sb.append(text[i])
                    i++
                }
                if (i < n && isBanglaConsonant(text[i])) {
                    sb.append(text[i])
                    i++
                    if (i < n && text[i] == '\u09BC') {
                        sb.append(text[i])
                        i++
                    }
                } else {
                    break
                }
            }

            // Consume trailing vowel signs (matras), anusvara, visarga, candrabindu, etc.
            while (i < n && isBanglaTrailingSign(text[i])) {
                sb.append(text[i])
                i++
            }

            tokens.add(sb.toString())
        }
        return tokens
    }

    private fun isBanglaConsonant(ch: Char): Boolean =
        (ch in '\u0995'..'\u09B9') ||
            (ch in '\u09DC'..'\u09DF') ||
            ch == '\u09F0' ||
            ch == '\u09F1'

    private fun isBanglaTrailingSign(ch: Char): Boolean =
        (ch in '\u09BE'..'\u09CC') ||
            ch == '\u09D7' ||
            ch == '\u09E2' ||
            ch == '\u09E3' ||
            ch == '\u0981' ||
            ch == '\u0982' ||
            ch == '\u0983' ||
            ch == '\u09BC'

    fun generatePuzzle(
        language: WordLanguage,
        size: WordSearchSize,
        random: Random = Random.Default,
        preferredTheme: String? = null,
    ): WordSearchPuzzle {
        val bank = when (language) {
            WordLanguage.ENGLISH -> WordSearchBank.englishByTheme
            WordLanguage.BANGLA -> WordSearchBank.banglaByTheme
        }
        val themes = bank.keys.toList()
        val chosenTheme = if (preferredTheme != null && preferredTheme in bank) {
            preferredTheme
        } else {
            themes[random.nextInt(themes.size)]
        }

        val themeCandidates = (bank[chosenTheme] ?: emptyList())
            .map { word -> word to splitTokens(word, language) }
            .filter { (_, tokens) -> tokens.size in 2..size.gridSize }
            .shuffled(random)

        val fallbackCandidates = bank
            .filterKeys { it != chosenTheme }
            .values
            .flatten()
            .map { word -> word to splitTokens(word, language) }
            .filter { (_, tokens) -> tokens.size in 2..size.gridSize }
            .shuffled(random)

        val orderedCandidates = themeCandidates + fallbackCandidates

        // Try multiple placements if needed so we always return targetWords cleanly
        repeat(12) {
            val attempt = tryBuildPuzzle(
                language = language,
                size = size,
                themeName = chosenTheme,
                candidates = orderedCandidates,
                random = random,
            )
            if (attempt.words.size == size.targetWords) {
                return attempt
            }
        }

        return tryBuildPuzzle(
            language = language,
            size = size,
            themeName = chosenTheme,
            candidates = orderedCandidates,
            random = random,
        )
    }

    private fun tryBuildPuzzle(
        language: WordLanguage,
        size: WordSearchSize,
        themeName: String,
        candidates: List<Pair<String, List<String>>>,
        random: Random,
    ): WordSearchPuzzle {
        val n = size.gridSize
        val board = Array<String?>(n * n) { null }
        val placed = mutableListOf<PlacedWord>()
        val usedWords = HashSet<String>()

        for ((rawWord, tokens) in candidates) {
            if (placed.size >= size.targetWords) break
            if (!usedWords.add(rawWord)) continue

            val placement = findValidPlacement(board, n, tokens, random)
            if (placement != null) {
                placement.forEachIndexed { idx, cell ->
                    board[cell.row * n + cell.col] = tokens[idx]
                }
                placed.add(
                    PlacedWord(
                        word = rawWord,
                        theme = themeName,
                        tokens = tokens,
                        cells = placement,
                        found = false,
                        colorIndex = placed.size,
                    )
                )
            }
        }

        val fillers = WordSearchBank.banglaFillerTokens
        for (idx in board.indices) {
            if (board[idx] == null) {
                board[idx] = when (language) {
                    WordLanguage.ENGLISH -> ('A' + random.nextInt(26)).toString()
                    WordLanguage.BANGLA -> fillers[random.nextInt(fillers.size)]
                }
            }
        }

        return WordSearchPuzzle(
            language = language,
            size = size,
            themeName = themeName,
            grid = board.map { it ?: "" },
            words = placed,
        )
    }

    private fun findValidPlacement(
        board: Array<String?>,
        n: Int,
        tokens: List<String>,
        random: Random,
    ): List<GridCell>? {
        val len = tokens.size
        val shuffledDirs = directions.shuffled(random)
        val positions = (0 until (n * n)).shuffled(random)

        var bestCells: List<GridCell>? = null
        var bestOverlap = -1

        // Sample positions/directions to favor natural word intersections without slow exhaustive loops
        for (pos in positions) {
            val startR = pos / n
            val startC = pos % n
            for (dir in shuffledDirs) {
                val endR = startR + dir.dr * (len - 1)
                val endC = startC + dir.dc * (len - 1)
                if (endR !in 0 until n || endC !in 0 until n) continue

                var valid = true
                var overlap = 0
                for (step in 0 until len) {
                    val r = startR + dir.dr * step
                    val c = startC + dir.dc * step
                    val existing = board[r * n + c]
                    if (existing != null) {
                        if (existing == tokens[step]) {
                            overlap++
                        } else {
                            valid = false
                            break
                        }
                    }
                }
                if (valid) {
                    val cells = List(len) { step ->
                        GridCell(startR + dir.dr * step, startC + dir.dc * step)
                    }
                    if (overlap > 0) return cells
                    if (overlap > bestOverlap) {
                        bestOverlap = overlap
                        bestCells = cells
                    }
                }
            }
            if (bestCells != null && random.nextInt(4) == 0) {
                return bestCells
            }
        }
        return bestCells
    }

    /**
     * Traces a straight horizontal, vertical, or 45-degree diagonal path from [start] to [end].
     */
    fun traceLineCells(
        start: GridCell,
        end: GridCell,
        gridSize: Int,
    ): List<GridCell> {
        if (start.row !in 0 until gridSize || start.col !in 0 until gridSize) return emptyList()
        val dr = end.row - start.row
        val dc = end.col - start.col
        if (dr == 0 && dc == 0) return listOf(start)

        val absDr = abs(dr)
        val absDc = abs(dc)

        // Snap to horizontal, vertical, or 45-degree diagonal
        val (stepR, stepC, steps) = when {
            absDr == 0 -> Triple(0, if (dc > 0) 1 else -1, absDc)
            absDc == 0 -> Triple(if (dr > 0) 1 else -1, 0, absDr)
            absDr >= absDc * 2 -> Triple(if (dr > 0) 1 else -1, 0, absDr)
            absDc >= absDr * 2 -> Triple(0, if (dc > 0) 1 else -1, absDc)
            else -> {
                val diagSteps = ((absDr + absDc) / 2f).roundToInt().coerceAtLeast(max(absDr, absDc))
                Triple(if (dr > 0) 1 else -1, if (dc > 0) 1 else -1, diagSteps)
            }
        }

        val cells = ArrayList<GridCell>(steps + 1)
        for (i in 0..steps) {
            val r = start.row + stepR * i
            val c = start.col + stepC * i
            if (r !in 0 until gridSize || c !in 0 until gridSize) break
            cells.add(GridCell(r, c))
        }
        return cells
    }

    fun findMatchingWordIndex(
        selectedCells: List<GridCell>,
        words: List<PlacedWord>,
    ): Int? {
        if (selectedCells.size < 2) return null
        val reversed = selectedCells.asReversed()
        return words.indexOfFirst { word ->
            !word.found && (word.cells == selectedCells || word.cells == reversed)
        }.takeIf { it >= 0 }
    }
}
