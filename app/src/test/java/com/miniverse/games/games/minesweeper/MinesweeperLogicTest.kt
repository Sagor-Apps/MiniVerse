package com.miniverse.games.games.minesweeper

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MinesweeperLogicTest {

    @Test
    fun firstTapAndNeighborsAreAlwaysMineFree() {
        MinesweeperDifficulty.entries.forEach { diff ->
            val empty = MinesweeperLogic.createEmptyGrid(diff.gridSize)
            val safeTap = (diff.gridSize * diff.gridSize) / 2
            val placed = MinesweeperLogic.placeMinesAfterFirstTap(
                cells = empty,
                size = diff.gridSize,
                mineCount = diff.mineCount,
                safeIndex = safeTap,
                random = Random(123 + diff.gridSize),
            )

            assertEquals(diff.mineCount, placed.count { it.hasMine })
            assertFalse(placed[safeTap].hasMine)
            MinesweeperLogic.neighbors(safeTap, diff.gridSize).forEach { n ->
                assertFalse("Neighbor $n of first tap had a mine", placed[n].hasMine)
            }
        }
    }

    @Test
    fun revealCellFloodFillsZeroRegionAndDetectsWin() {
        val size = 4
        val mineIdx = 15
        val empty = MinesweeperLogic.createEmptyGrid(size)
        val withOneMine = empty.mapIndexed { idx, cell ->
            val adj = if (idx == mineIdx) 0 else MinesweeperLogic.neighbors(idx, size).count { it == mineIdx }
            cell.copy(hasMine = idx == mineIdx, adjacentMines = adj)
        }

        val result = MinesweeperLogic.revealCell(withOneMine, size = size, index = 0)
        assertFalse(result.hitMine)
        assertTrue(result.won)
        assertTrue(result.cells[mineIdx].isFlagged)
        assertFalse(result.cells[mineIdx].isRevealed)
        assertEquals(15, result.cells.count { it.isRevealed })
    }

    @Test
    fun revealMineEndsGameAndRevealsAllMines() {
        val size = 5
        val empty = MinesweeperLogic.createEmptyGrid(size)
        val placed = MinesweeperLogic.placeMinesAfterFirstTap(empty, size, 5, safeIndex = 0, random = Random(7))
        val mineIndex = placed.indexOfFirst { it.hasMine }

        val result = MinesweeperLogic.revealCell(placed, size, mineIndex)
        assertTrue(result.hitMine)
        assertFalse(result.won)
        assertTrue(result.cells[mineIndex].isTriggeredMine)
        assertEquals(5, result.cells.count { it.hasMine && it.isRevealed })
    }
}
