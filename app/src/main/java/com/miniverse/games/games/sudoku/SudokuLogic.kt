package com.miniverse.games.games.sudoku

import kotlin.random.Random

/**
 * Pure Kotlin 9x9 Sudoku generator, uniqueness-verifying backtracking solver, and conflict detector.
 */
object SudokuLogic {

    data class GeneratedPuzzle(
        val puzzle: List<Int>,
        val solution: List<Int>,
    )

    fun generatePuzzle(
        difficulty: SudokuDifficulty,
        random: Random = Random.Default,
    ): GeneratedPuzzle {
        val full = IntArray(81)
        solveRandom(full, random)
        val solution = full.toList()

        val puzzle = full.copyOf()
        val indices = (0 until 81).shuffled(random)
        var givens = 81

        for (idx in indices) {
            if (givens <= difficulty.targetGivens) break
            val backup = puzzle[idx]
            puzzle[idx] = 0
            if (countSolutions(puzzle.copyOf(), limit = 2) == 1) {
                givens--
            } else {
                puzzle[idx] = backup
            }
        }

        return GeneratedPuzzle(
            puzzle = puzzle.toList(),
            solution = solution,
        )
    }

    fun solveRandom(board: IntArray, random: Random = Random.Default): Boolean {
        val emptyIdx = findBestEmptyCell(board) ?: return true
        val digits = (1..9).shuffled(random)
        for (d in digits) {
            if (isValidPlacement(board, emptyIdx, d)) {
                board[emptyIdx] = d
                if (solveRandom(board, random)) return true
                board[emptyIdx] = 0
            }
        }
        return false
    }

    fun countSolutions(board: IntArray, limit: Int = 2): Int {
        val emptyIdx = findBestEmptyCell(board) ?: return 1
        var count = 0
        for (d in 1..9) {
            if (isValidPlacement(board, emptyIdx, d)) {
                board[emptyIdx] = d
                count += countSolutions(board, limit - count)
                board[emptyIdx] = 0
                if (count >= limit) return count
            }
        }
        return count
    }

    /**
     * Minimum Remaining Values (MRV) heuristic to keep uniqueness checks sub-millisecond.
     */
    private fun findBestEmptyCell(board: IntArray): Int? {
        var bestIdx = -1
        var bestCount = 10
        for (i in 0 until 81) {
            if (board[i] != 0) continue
            var options = 0
            for (d in 1..9) {
                if (isValidPlacement(board, i, d)) options++
            }
            if (options == 0) return i
            if (options < bestCount) {
                bestCount = options
                bestIdx = i
                if (options == 1) return i
            }
        }
        return if (bestIdx == -1) null else bestIdx
    }

    fun isValidPlacement(board: IntArray, index: Int, digit: Int): Boolean {
        val row = index / 9
        val col = index % 9
        for (i in 0 until 9) {
            if (board[row * 9 + i] == digit) return false
            if (board[i * 9 + col] == digit) return false
        }
        val boxRow = (row / 3) * 3
        val boxCol = (col / 3) * 3
        for (r in boxRow until boxRow + 3) {
            for (c in boxCol until boxCol + 3) {
                if (board[r * 9 + c] == digit) return false
            }
        }
        return true
    }

    fun findConflicts(board: List<Int>): Set<Int> {
        val conflicts = mutableSetOf<Int>()
        for (i in 0 until 81) {
            val value = board[i]
            if (value == 0) continue
            val row = i / 9
            val col = i % 9
            for (j in 0 until 9) {
                val rowPeer = row * 9 + j
                if (rowPeer != i && board[rowPeer] == value) {
                    conflicts.add(i)
                    conflicts.add(rowPeer)
                }
                val colPeer = j * 9 + col
                if (colPeer != i && board[colPeer] == value) {
                    conflicts.add(i)
                    conflicts.add(colPeer)
                }
            }
            val boxRow = (row / 3) * 3
            val boxCol = (col / 3) * 3
            for (r in boxRow until boxRow + 3) {
                for (c in boxCol until boxCol + 3) {
                    val boxPeer = r * 9 + c
                    if (boxPeer != i && board[boxPeer] == value) {
                        conflicts.add(i)
                        conflicts.add(boxPeer)
                    }
                }
            }
        }
        return conflicts
    }

    fun isSolved(board: List<Int>, solution: List<Int>): Boolean {
        if (board.size != 81 || solution.size != 81) return false
        return board == solution || (board.none { it == 0 } && findConflicts(board).isEmpty())
    }
}
