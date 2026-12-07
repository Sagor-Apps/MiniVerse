package com.miniverse.games.games.game2048

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class Game2048LogicTest {

    @Test
    fun `slideAndMergeLine merges two pairs once per move`() {
        val (merged, score) = Game2048Logic.slideAndMergeLine(listOf(2, 2, 2, 2))
        assertEquals(listOf(4, 4, 0, 0), merged)
        assertEquals(8, score)
    }

    @Test
    fun `slideAndMergeLine does not chain-merge newly created tile`() {
        val (merged, score) = Game2048Logic.slideAndMergeLine(listOf(2, 2, 4, 0))
        assertEquals(listOf(4, 4, 0, 0), merged)
        assertEquals(4, score)
    }

    @Test
    fun `move left shifts tiles and spawns one new tile`() {
        val board = listOf(
            0, 2, 0, 2,
            0, 0, 0, 0,
            0, 0, 0, 0,
            0, 0, 0, 0,
        )
        val result = Game2048Logic.move(board, MoveDirection.LEFT, Random(42))
        assertTrue(result.changed)
        assertEquals(4, result.scoreGained)
        assertEquals(4, result.board[0])
        assertEquals(2, result.board.count { it != 0 })
    }

    @Test
    fun `move returns unchanged when tiles are blocked`() {
        val board = listOf(
            2, 4, 8, 16,
            0, 0, 0, 0,
            0, 0, 0, 0,
            0, 0, 0, 0,
        )
        val result = Game2048Logic.move(board, MoveDirection.UP, Random(1))
        assertFalse(result.changed)
        assertEquals(board, result.board)
    }

    @Test
    fun `canMove returns false on locked board and true when adjacent pair matches`() {
        val locked = listOf(
            2, 4, 8, 16,
            32, 64, 128, 256,
            512, 1024, 2, 4,
            8, 16, 32, 64,
        )
        assertFalse(Game2048Logic.canMove(locked))

        val mergeable = locked.toMutableList().apply { this[15] = 32 }
        assertTrue(Game2048Logic.canMove(mergeable))
    }

    @Test
    fun `has2048Tile detects win condition`() {
        val board = MutableList(16) { 0 }.apply { this[5] = 2048 }
        assertTrue(Game2048Logic.has2048Tile(board))
    }
}
