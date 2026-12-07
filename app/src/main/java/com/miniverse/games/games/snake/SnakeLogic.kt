package com.miniverse.games.games.snake

import kotlin.random.Random

/**
 * Pure Kotlin Snake movement, collision, speed scaling, and food spawning logic.
 */
object SnakeLogic {

    const val DEFAULT_GRID_SIZE = 18

    data class StepResult(
        val nextSnake: List<GridPoint>,
        val ateFood: Boolean,
        val collided: Boolean,
        val nextFood: GridPoint,
    )

    fun initialSnake(gridSize: Int = DEFAULT_GRID_SIZE): List<GridPoint> {
        val cy = gridSize / 2
        val cx = gridSize / 3
        return listOf(
            GridPoint(cx + 2, cy),
            GridPoint(cx + 1, cy),
            GridPoint(cx, cy),
        )
    }

    fun step(
        snake: List<GridPoint>,
        direction: SnakeDirection,
        food: GridPoint,
        gridSize: Int,
        wrapWalls: Boolean,
        random: Random = Random.Default,
    ): StepResult {
        val head = snake.first()
        var nextX = head.x + direction.dx
        var nextY = head.y + direction.dy

        if (wrapWalls) {
            nextX = ((nextX % gridSize) + gridSize) % gridSize
            nextY = ((nextY % gridSize) + gridSize) % gridSize
        } else {
            if (nextX !in 0 until gridSize || nextY !in 0 until gridSize) {
                return StepResult(
                    nextSnake = snake,
                    ateFood = false,
                    collided = true,
                    nextFood = food,
                )
            }
        }

        val nextHead = GridPoint(nextX, nextY)
        val ateFood = nextHead == food

        // Tail vacates its cell on a normal move, so moving into the current tail is valid unless growing
        val bodyToCheck = if (ateFood) snake else snake.dropLast(1)
        if (nextHead in bodyToCheck) {
            return StepResult(
                nextSnake = snake,
                ateFood = false,
                collided = true,
                nextFood = food,
            )
        }

        val nextSnake = buildList(snake.size + if (ateFood) 1 else 0) {
            add(nextHead)
            addAll(if (ateFood) snake else snake.dropLast(1))
        }

        val nextFood = if (ateFood) {
            spawnFood(nextSnake, gridSize, random) ?: food
        } else {
            food
        }

        return StepResult(
            nextSnake = nextSnake,
            ateFood = ateFood,
            collided = false,
            nextFood = nextFood,
        )
    }

    fun spawnFood(
        snake: List<GridPoint>,
        gridSize: Int,
        random: Random = Random.Default,
    ): GridPoint? {
        val occupied = snake.toHashSet()
        val free = ArrayList<GridPoint>(gridSize * gridSize)
        for (y in 0 until gridSize) {
            for (x in 0 until gridSize) {
                val pt = GridPoint(x, y)
                if (pt !in occupied) free.add(pt)
            }
        }
        if (free.isEmpty()) return null
        return free[random.nextInt(free.size)]
    }

    fun tickIntervalMs(score: Int): Long {
        val reduction = (score / 10) * 4L
        return (165L - reduction).coerceAtLeast(75L)
    }
}
