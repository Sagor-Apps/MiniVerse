package com.miniverse.games.games.sudoku

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SudokuLogicTest {

    @Test
    fun generatedPuzzlesHaveUniqueSolutionAndValidGivens() {
        SudokuDifficulty.entries.forEach { diff ->
            val generated = SudokuLogic.generatePuzzle(diff, Random(42 + diff.ordinal))
            assertEquals(81, generated.puzzle.size)
            assertEquals(81, generated.solution.size)
            assertTrue(SudokuLogic.findConflicts(generated.solution).isEmpty())
            assertTrue(generated.solution.none { it == 0 })

            val solutionCount = SudokuLogic.countSolutions(generated.puzzle.toIntArray(), limit = 2)
            assertEquals("Expected unique solution for ${diff.label}", 1, solutionCount)

            val givens = generated.puzzle.count { it != 0 }
            assertTrue("Givens count $givens out of expected bounds", givens >= diff.targetGivens)
        }
    }

    @Test
    fun conflictDetectionFlagsRowColAndBoxDuplicates() {
        val board = MutableList(81) { 0 }
        board[0] = 5
        board[8] = 5 // same row
        board[27] = 5 // same col
        board[10] = 5 // same 3x3 box

        val conflicts = SudokuLogic.findConflicts(board)
        assertTrue(0 in conflicts)
        assertTrue(8 in conflicts)
        assertTrue(27 in conflicts)
        assertTrue(10 in conflicts)
    }

    @Test
    fun isSolvedDetectsValidFullSolution() {
        val generated = SudokuLogic.generatePuzzle(SudokuDifficulty.EASY, Random(99))
        assertFalse(SudokuLogic.isSolved(generated.puzzle, generated.solution))
        assertTrue(SudokuLogic.isSolved(generated.solution, generated.solution))
    }
}
