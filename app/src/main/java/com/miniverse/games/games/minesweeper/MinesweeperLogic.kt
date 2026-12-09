package com.miniverse.games.games.minesweeper

import kotlin.random.Random

/**
 * Pure Kotlin Minesweeper grid builder, first-click-safe mine placer, and flood-fill reveal engine.
 */
object MinesweeperLogic {

    fun createEmptyGrid(size: Int): List<MineCell> =
        List(size * size) { MineCell(index = it) }

    fun neighbors(index: Int, size: Int): List<Int> {
        val r = index / size
        val c = index % size
        val result = ArrayList<Int>(8)
        for (dr in -1..1) {
            for (dc in -1..1) {
                if (dr == 0 && dc == 0) continue
                val nr = r + dr
                val nc = c + dc
                if (nr in 0 until size && nc in 0 until size) {
                    result.add(nr * size + nc)
                }
            }
        }
        return result
    }

    /**
     * Places [mineCount] mines guaranteeing [safeIndex] (and its immediate neighbors when possible)
     * remain mine-free on the first tap.
     */
    fun placeMinesAfterFirstTap(
        cells: List<MineCell>,
        size: Int,
        mineCount: Int,
        safeIndex: Int,
        random: Random = Random.Default,
    ): List<MineCell> {
        val safeZone = (neighbors(safeIndex, size) + safeIndex).toSet()
        val preferredCandidates = cells.indices.filter { it !in safeZone }.shuffled(random)
        val candidates = if (preferredCandidates.size >= mineCount) {
            preferredCandidates
        } else {
            cells.indices.filter { it != safeIndex }.shuffled(random)
        }

        val mineIndices = candidates.take(mineCount).toHashSet()
        return cells.mapIndexed { idx, cell ->
            val isMine = idx in mineIndices
            val adj = if (isMine) 0 else neighbors(idx, size).count { it in mineIndices }
            cell.copy(hasMine = isMine, adjacentMines = adj)
        }
    }

    data class RevealResult(
        val cells: List<MineCell>,
        val hitMine: Boolean,
        val won: Boolean,
    )

    fun revealCell(
        cells: List<MineCell>,
        size: Int,
        index: Int,
    ): RevealResult {
        val target = cells.getOrNull(index) ?: return RevealResult(cells, hitMine = false, won = false)
        if (target.isRevealed || target.isFlagged) {
            return RevealResult(cells, hitMine = false, won = false)
        }

        val updated = cells.toMutableList()

        if (target.hasMine) {
            for (i in updated.indices) {
                if (updated[i].hasMine) {
                    updated[i] = updated[i].copy(
                        isRevealed = true,
                        isTriggeredMine = i == index,
                    )
                }
            }
            return RevealResult(updated, hitMine = true, won = false)
        }

        // BFS flood-fill for zero-neighbor cells
        val queue = ArrayDeque<Int>()
        val visited = hashSetOf<Int>()
        queue.addLast(index)
        visited.add(index)

        while (queue.isNotEmpty()) {
            val currentIdx = queue.removeFirst()
            val cell = updated[currentIdx]
            if (cell.isFlagged || cell.hasMine) continue
            updated[currentIdx] = cell.copy(isRevealed = true)

            if (cell.adjacentMines == 0) {
                for (n in neighbors(currentIdx, size)) {
                    if (n !in visited && !updated[n].isRevealed && !updated[n].isFlagged) {
                        visited.add(n)
                        queue.addLast(n)
                    }
                }
            }
        }

        val won = updated.all { it.hasMine || it.isRevealed }
        if (won) {
            for (i in updated.indices) {
                if (updated[i].hasMine && !updated[i].isFlagged) {
                    updated[i] = updated[i].copy(isFlagged = true)
                }
            }
        }
        return RevealResult(updated, hitMine = false, won = won)
    }

    fun toggleFlag(cells: List<MineCell>, index: Int): List<MineCell> {
        val target = cells.getOrNull(index) ?: return cells
        if (target.isRevealed) return cells
        return cells.toMutableList().apply {
            this[index] = target.copy(isFlagged = !target.isFlagged)
        }
    }
}
