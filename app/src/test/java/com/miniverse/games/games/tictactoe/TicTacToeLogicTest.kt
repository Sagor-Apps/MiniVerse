package com.miniverse.games.games.tictactoe

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TicTacToeLogicTest {

    @Test
    fun `minimax takes immediate winning move`() {
        // O has 0 and 1, empty at 2
        val board = listOf(
            PlayerMark.O, PlayerMark.O, null,
            PlayerMark.X, PlayerMark.X, null,
            null, null, null,
        )
        val move = TicTacToeLogic.bestMinimaxMove(board, PlayerMark.O)
        assertEquals(2, move)
    }

    @Test
    fun `minimax blocks opponent immediate winning threat`() {
        // X threatens row 0 (0, 1 -> 2)
        val board = listOf(
            PlayerMark.X, PlayerMark.X, null,
            null, PlayerMark.O, null,
            null, null, null,
        )
        val move = TicTacToeLogic.bestMinimaxMove(board, PlayerMark.O)
        assertEquals(2, move)
    }

    @Test
    fun `hard minimax never loses from any human opening`() {
        fun verifyUnbeatable(board: List<PlayerMark?>, isHumanTurn: Boolean) {
            val win = TicTacToeLogic.checkWinner(board)
            if (win != null) {
                assertTrue("AI must never lose to human", win.winner != PlayerMark.X)
                return
            }
            if (TicTacToeLogic.isBoardFull(board)) return

            if (isHumanTurn) {
                for (move in TicTacToeLogic.availableMoves(board)) {
                    val next = board.toMutableList().apply { this[move] = PlayerMark.X }
                    verifyUnbeatable(next, isHumanTurn = false)
                }
            } else {
                val aiMove = TicTacToeLogic.bestMinimaxMove(board, PlayerMark.O)
                assertNotNull(aiMove)
                val next = board.toMutableList().apply { this[aiMove!!] = PlayerMark.O }
                verifyUnbeatable(next, isHumanTurn = true)
            }
        }

        verifyUnbeatable(List(9) { null }, isHumanTurn = true)
    }

    @Test
    fun `checkWinner detects diagonal win`() {
        val board = listOf(
            PlayerMark.X, PlayerMark.O, null,
            PlayerMark.O, PlayerMark.X, null,
            null, null, PlayerMark.X,
        )
        val win = TicTacToeLogic.checkWinner(board)
        assertNotNull(win)
        assertEquals(PlayerMark.X, win?.winner)
        assertEquals(listOf(0, 4, 8), win?.cells)
    }

    @Test
    fun `checkWinner returns null on ongoing game`() {
        val board = listOf(
            PlayerMark.X, PlayerMark.O, PlayerMark.X,
            null, null, null,
            null, null, null,
        )
        assertNull(TicTacToeLogic.checkWinner(board))
    }
}
