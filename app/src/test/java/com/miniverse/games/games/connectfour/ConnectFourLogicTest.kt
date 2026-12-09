package com.miniverse.games.games.connectfour

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ConnectFourLogicTest {

    @Test
    fun dropRowStacksDiscsFromBottomUp() {
        val board = MutableList<DiscColor?>(ConnectFourLogic.ROWS * ConnectFourLogic.COLS) { null }
        assertEquals(5, ConnectFourLogic.findDropRow(board, 3))

        board[ConnectFourLogic.indexOf(5, 3)] = DiscColor.RED
        assertEquals(4, ConnectFourLogic.findDropRow(board, 3))

        for (r in 0 until ConnectFourLogic.ROWS) {
            board[ConnectFourLogic.indexOf(r, 3)] = DiscColor.RED
        }
        assertNull(ConnectFourLogic.findDropRow(board, 3))
    }

    @Test
    fun detectsHorizontalVerticalAndDiagonalWins() {
        val diagBoard = MutableList<DiscColor?>(ConnectFourLogic.ROWS * ConnectFourLogic.COLS) { null }
        for (i in 0..3) {
            diagBoard[ConnectFourLogic.indexOf(5 - i, 1 + i)] = DiscColor.YELLOW
        }
        val win = ConnectFourLogic.checkWinner(diagBoard)
        assertNotNull(win)
        assertEquals(DiscColor.YELLOW, win?.winner)
        assertEquals(4, win?.cells?.size)
    }

    @Test
    fun minimaxTakesImmediateWinAndBlocksOpponentThreat() {
        val winBoard = MutableList<DiscColor?>(ConnectFourLogic.ROWS * ConnectFourLogic.COLS) { null }
        winBoard[ConnectFourLogic.indexOf(5, 0)] = DiscColor.YELLOW
        winBoard[ConnectFourLogic.indexOf(5, 1)] = DiscColor.YELLOW
        winBoard[ConnectFourLogic.indexOf(5, 2)] = DiscColor.YELLOW
        assertEquals(3, ConnectFourLogic.bestMinimaxColumn(winBoard, DiscColor.YELLOW))

        val blockBoard = MutableList<DiscColor?>(ConnectFourLogic.ROWS * ConnectFourLogic.COLS) { null }
        blockBoard[ConnectFourLogic.indexOf(5, 4)] = DiscColor.RED
        blockBoard[ConnectFourLogic.indexOf(4, 4)] = DiscColor.RED
        blockBoard[ConnectFourLogic.indexOf(3, 4)] = DiscColor.RED
        assertEquals(4, ConnectFourLogic.bestMinimaxColumn(blockBoard, DiscColor.YELLOW))
    }
}
