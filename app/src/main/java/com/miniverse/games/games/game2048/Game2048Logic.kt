package com.miniverse.games.games.game2048

import kotlin.random.Random

/**
 * Pure Kotlin 2048 game logic (4x4 board represented as a 16-element row-major list).
 */
object Game2048Logic {

    const val GRID_SIZE = 4

    data class MoveResult(
        val board: List<Int>,
        val scoreGained: Int,
        val changed: Boolean,
        val mergedIndices: Set<Int>,
        val spawnedIndex: Int?,
    )

    fun createInitialBoard(random: Random = Random.Default): List<Int> {
        val board = MutableList(GRID_SIZE * GRID_SIZE) { 0 }
        val first = spawnRandomTile(board, random)
        return spawnRandomTile(first.first, random).first
    }

    fun slideAndMergeLine(line: List<Int>): Pair<List<Int>, Int> {
        val nonZero = line.filter { it != 0 }
        val merged = mutableListOf<Int>()
        var score = 0
        var i = 0
        while (i < nonZero.size) {
            if (i + 1 < nonZero.size && nonZero[i] == nonZero[i + 1]) {
                val sum = nonZero[i] * 2
                merged.add(sum)
                score += sum
                i += 2
            } else {
                merged.add(nonZero[i])
                i += 1
            }
        }
        while (merged.size < GRID_SIZE) {
            merged.add(0)
        }
        return merged to score
    }

    fun move(
        board: List<Int>,
        direction: MoveDirection,
        random: Random = Random.Default,
    ): MoveResult {
        require(board.size == GRID_SIZE * GRID_SIZE) { "Board must have 16 cells" }

        val next = MutableList(GRID_SIZE * GRID_SIZE) { 0 }
        var totalGained = 0
        val mergedIndices = mutableSetOf<Int>()

        for (lineIdx in 0 until GRID_SIZE) {
            val indices = lineIndices(lineIdx, direction)
            val lineValues = indices.map { board[it] }
            val (slid, gained) = slideAndMergeLine(lineValues)
            totalGained += gained

            // Identify which output positions resulted from a merge
            val nonZeroInputCount = lineValues.count { it != 0 }
            val nonZeroOutputCount = slid.count { it != 0 }
            val mergeCount = nonZeroInputCount - nonZeroOutputCount

            for (pos in 0 until GRID_SIZE) {
                val targetIndex = indices[pos]
                next[targetIndex] = slid[pos]
            }

            if (mergeCount > 0) {
                // Mark merged cells where value doubled compared to sliding without merge
                var inputCursor = 0
                val nonZeroInputs = lineValues.filter { it != 0 }
                var outPos = 0
                while (inputCursor < nonZeroInputs.size && outPos < GRID_SIZE) {
                    if (inputCursor + 1 < nonZeroInputs.size && nonZeroInputs[inputCursor] == nonZeroInputs[inputCursor + 1]) {
                        mergedIndices.add(indices[outPos])
                        inputCursor += 2
                    } else {
                        inputCursor += 1
                    }
                    outPos += 1
                }
            }
        }

        val changed = next != board
        if (!changed) {
            return MoveResult(
                board = board,
                scoreGained = 0,
                changed = false,
                mergedIndices = emptySet(),
                spawnedIndex = null,
            )
        }

        val (withSpawn, spawnedIdx) = spawnRandomTile(next, random)
        return MoveResult(
            board = withSpawn,
            scoreGained = totalGained,
            changed = true,
            mergedIndices = mergedIndices,
            spawnedIndex = spawnedIdx,
        )
    }

    fun spawnRandomTile(
        board: List<Int>,
        random: Random = Random.Default,
    ): Pair<List<Int>, Int?> {
        val emptyIndices = board.indices.filter { board[it] == 0 }
        if (emptyIndices.isEmpty()) return board to null
        val chosen = emptyIndices[random.nextInt(emptyIndices.size)]
        val value = if (random.nextFloat() < 0.9f) 2 else 4
        val updated = board.toMutableList()
        updated[chosen] = value
        return updated to chosen
    }

    fun has2048Tile(board: List<Int>): Boolean = board.any { it >= 2048 }

    fun canMove(board: List<Int>): Boolean {
        if (board.any { it == 0 }) return true
        for (r in 0 until GRID_SIZE) {
            for (c in 0 until GRID_SIZE) {
                val v = board[r * GRID_SIZE + c]
                if (c + 1 < GRID_SIZE && board[r * GRID_SIZE + c + 1] == v) return true
                if (r + 1 < GRID_SIZE && board[(r + 1) * GRID_SIZE + c] == v) return true
            }
        }
        return false
    }

    private fun lineIndices(lineIdx: Int, direction: MoveDirection): List<Int> {
        return when (direction) {
            MoveDirection.LEFT -> (0 until GRID_SIZE).map { c -> lineIdx * GRID_SIZE + c }
            MoveDirection.RIGHT -> (GRID_SIZE - 1 downTo 0).map { c -> lineIdx * GRID_SIZE + c }
            MoveDirection.UP -> (0 until GRID_SIZE).map { r -> r * GRID_SIZE + lineIdx }
            MoveDirection.DOWN -> (GRID_SIZE - 1 downTo 0).map { r -> r * GRID_SIZE + lineIdx }
        }
    }
}
