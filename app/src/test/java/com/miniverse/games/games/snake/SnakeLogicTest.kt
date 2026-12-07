package com.miniverse.games.games.snake

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class SnakeLogicTest {

    @Test
    fun `step detects solid wall collision`() {
        val snake = listOf(GridPoint(9, 5), GridPoint(8, 5), GridPoint(7, 5))
        val result = SnakeLogic.step(
            snake = snake,
            direction = SnakeDirection.RIGHT,
            food = GridPoint(1, 1),
            gridSize = 10,
            wrapWalls = false,
        )
        assertTrue(result.collided)
    }

    @Test
    fun `step wraps around walls when wrapWalls is enabled`() {
        val snake = listOf(GridPoint(9, 5), GridPoint(8, 5), GridPoint(7, 5))
        val result = SnakeLogic.step(
            snake = snake,
            direction = SnakeDirection.RIGHT,
            food = GridPoint(1, 1),
            gridSize = 10,
            wrapWalls = true,
        )
        assertFalse(result.collided)
        assertEquals(GridPoint(0, 5), result.nextSnake.first())
    }

    @Test
    fun `step detects self collision`() {
        val snake = listOf(
            GridPoint(4, 4),
            GridPoint(5, 4),
            GridPoint(5, 5),
            GridPoint(4, 5),
            GridPoint(3, 5),
            GridPoint(3, 4),
        )
        val result = SnakeLogic.step(
            snake = snake,
            direction = SnakeDirection.DOWN,
            food = GridPoint(0, 0),
            gridSize = 10,
            wrapWalls = false,
        )
        assertTrue(result.collided)
    }

    @Test
    fun `step grows snake and respawns food when eating`() {
        val snake = listOf(GridPoint(4, 4), GridPoint(3, 4), GridPoint(2, 4))
        val food = GridPoint(5, 4)
        val result = SnakeLogic.step(
            snake = snake,
            direction = SnakeDirection.RIGHT,
            food = food,
            gridSize = 10,
            wrapWalls = false,
            random = Random(7),
        )
        assertFalse(result.collided)
        assertTrue(result.ateFood)
        assertEquals(4, result.nextSnake.size)
        assertEquals(food, result.nextSnake.first())
        assertFalse(result.nextFood in result.nextSnake)
    }

    @Test
    fun `moving into vacating tail tip does not collide`() {
        val snake = listOf(
            GridPoint(4, 4),
            GridPoint(5, 4),
            GridPoint(5, 5),
            GridPoint(4, 5),
        )
        val result = SnakeLogic.step(
            snake = snake,
            direction = SnakeDirection.DOWN,
            food = GridPoint(0, 0),
            gridSize = 10,
            wrapWalls = false,
        )
        assertFalse(result.collided)
        assertEquals(GridPoint(4, 5), result.nextSnake.first())
    }
}
