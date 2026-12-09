package com.miniverse.games.games.connectfour

import kotlin.random.Random

/**
 * Pure Kotlin Connect Four rules, win detection, and Alpha-Beta Minimax AI.
 */
object ConnectFourLogic {

    const val ROWS = 6
    const val COLS = 7
    private val centerOrderCols = listOf(3, 2, 4, 1, 5, 0, 6)

    data class WinResult(
        val winner: DiscColor,
        val cells: Set<Int>,
    )

    fun indexOf(row: Int, col: Int): Int = row * COLS + col

    fun findDropRow(board: List<DiscColor?>, col: Int): Int? {
        if (col !in 0 until COLS) return null
        for (r in ROWS - 1 downTo 0) {
            if (board[indexOf(r, col)] == null) return r
        }
        return null
    }

    fun validColumns(board: List<DiscColor?>): List<Int> =
        centerOrderCols.filter { board[indexOf(0, it)] == null }

    fun isBoardFull(board: List<DiscColor?>): Boolean =
        (0 until COLS).all { board[indexOf(0, it)] != null }

    fun checkWinner(board: List<DiscColor?>): WinResult? {
        // Horizontal
        for (r in 0 until ROWS) {
            for (c in 0..COLS - 4) {
                val d = board[indexOf(r, c)] ?: continue
                if (board[indexOf(r, c + 1)] == d &&
                    board[indexOf(r, c + 2)] == d &&
                    board[indexOf(r, c + 3)] == d
                ) {
                    return WinResult(
                        d,
                        setOf(indexOf(r, c), indexOf(r, c + 1), indexOf(r, c + 2), indexOf(r, c + 3)),
                    )
                }
            }
        }
        // Vertical
        for (r in 0..ROWS - 4) {
            for (c in 0 until COLS) {
                val d = board[indexOf(r, c)] ?: continue
                if (board[indexOf(r + 1, c)] == d &&
                    board[indexOf(r + 2, c)] == d &&
                    board[indexOf(r + 3, c)] == d
                ) {
                    return WinResult(
                        d,
                        setOf(indexOf(r, c), indexOf(r + 1, c), indexOf(r + 2, c), indexOf(r + 3, c)),
                    )
                }
            }
        }
        // Diagonal down-right
        for (r in 0..ROWS - 4) {
            for (c in 0..COLS - 4) {
                val d = board[indexOf(r, c)] ?: continue
                if (board[indexOf(r + 1, c + 1)] == d &&
                    board[indexOf(r + 2, c + 2)] == d &&
                    board[indexOf(r + 3, c + 3)] == d
                ) {
                    return WinResult(
                        d,
                        setOf(indexOf(r, c), indexOf(r + 1, c + 1), indexOf(r + 2, c + 2), indexOf(r + 3, c + 3)),
                    )
                }
            }
        }
        // Diagonal up-right
        for (r in 3 until ROWS) {
            for (c in 0..COLS - 4) {
                val d = board[indexOf(r, c)] ?: continue
                if (board[indexOf(r - 1, c + 1)] == d &&
                    board[indexOf(r - 2, c + 2)] == d &&
                    board[indexOf(r - 3, c + 3)] == d
                ) {
                    return WinResult(
                        d,
                        setOf(indexOf(r, c), indexOf(r - 1, c + 1), indexOf(r - 2, c + 2), indexOf(r - 3, c + 3)),
                    )
                }
            }
        }
        return null
    }

    fun chooseCpuColumn(
        board: List<DiscColor?>,
        aiDisc: DiscColor,
        difficulty: ConnectFourDifficulty,
        random: Random = Random.Default,
    ): Int? {
        val valid = validColumns(board)
        if (valid.isEmpty()) return null

        return when (difficulty) {
            ConnectFourDifficulty.EASY -> valid[random.nextInt(valid.size)]
            ConnectFourDifficulty.MEDIUM -> {
                if (random.nextFloat() < 0.65f) {
                    bestMinimaxColumn(board, aiDisc, maxDepth = 3)
                } else {
                    valid[random.nextInt(valid.size)]
                }
            }
            ConnectFourDifficulty.HARD -> bestMinimaxColumn(board, aiDisc, maxDepth = 5)
        }
    }

    fun bestMinimaxColumn(
        board: List<DiscColor?>,
        aiDisc: DiscColor,
        maxDepth: Int = 5,
    ): Int? {
        val valid = validColumns(board)
        if (valid.isEmpty()) return null

        val mutable = board.toMutableList()
        val humanDisc = aiDisc.opponent()

        // Immediate winning move shortcut
        for (col in valid) {
            val row = findDropRow(mutable, col) ?: continue
            mutable[indexOf(row, col)] = aiDisc
            val won = checkWinner(mutable)?.winner == aiDisc
            mutable[indexOf(row, col)] = null
            if (won) return col
        }

        // Immediate opponent win block shortcut
        for (col in valid) {
            val row = findDropRow(mutable, col) ?: continue
            mutable[indexOf(row, col)] = humanDisc
            val humanWins = checkWinner(mutable)?.winner == humanDisc
            mutable[indexOf(row, col)] = null
            if (humanWins) return col
        }

        var bestCol = valid.first()
        var bestScore = Int.MIN_VALUE

        for (col in valid) {
            val row = findDropRow(mutable, col) ?: continue
            mutable[indexOf(row, col)] = aiDisc
            val score = minimax(
                board = mutable,
                depth = maxDepth - 1,
                isMaximizing = false,
                aiDisc = aiDisc,
                humanDisc = humanDisc,
                alpha = Int.MIN_VALUE,
                beta = Int.MAX_VALUE,
            )
            mutable[indexOf(row, col)] = null
            if (score > bestScore) {
                bestScore = score
                bestCol = col
            }
        }
        return bestCol
    }

    private fun minimax(
        board: MutableList<DiscColor?>,
        depth: Int,
        isMaximizing: Boolean,
        aiDisc: DiscColor,
        humanDisc: DiscColor,
        alpha: Int,
        beta: Int,
    ): Int {
        val win = checkWinner(board)
        if (win != null) {
            return if (win.winner == aiDisc) 100_000 + depth else -100_000 - depth
        }
        if (isBoardFull(board)) return 0
        if (depth <= 0) return evaluatePosition(board, aiDisc, humanDisc)

        val valid = validColumns(board)
        var a = alpha
        var b = beta

        if (isMaximizing) {
            var best = Int.MIN_VALUE
            for (col in valid) {
                val row = findDropRow(board, col) ?: continue
                board[indexOf(row, col)] = aiDisc
                val score = minimax(board, depth - 1, false, aiDisc, humanDisc, a, b)
                board[indexOf(row, col)] = null
                if (score > best) best = score
                if (best > a) a = best
                if (b <= a) break
            }
            return best
        } else {
            var best = Int.MAX_VALUE
            for (col in valid) {
                val row = findDropRow(board, col) ?: continue
                board[indexOf(row, col)] = humanDisc
                val score = minimax(board, depth - 1, true, aiDisc, humanDisc, a, b)
                board[indexOf(row, col)] = null
                if (score < best) best = score
                if (best < b) b = best
                if (b <= a) break
            }
            return best
        }
    }

    private fun evaluatePosition(
        board: List<DiscColor?>,
        aiDisc: DiscColor,
        humanDisc: DiscColor,
    ): Int {
        var score = 0
        // Center column preference
        var centerCount = 0
        for (r in 0 until ROWS) {
            if (board[indexOf(r, COLS / 2)] == aiDisc) centerCount++
        }
        score += centerCount * 4

        // Score all 4-cell windows
        for (r in 0 until ROWS) {
            for (c in 0..COLS - 4) {
                score += scoreWindow(
                    board[indexOf(r, c)],
                    board[indexOf(r, c + 1)],
                    board[indexOf(r, c + 2)],
                    board[indexOf(r, c + 3)],
                    aiDisc,
                    humanDisc,
                )
            }
        }
        for (r in 0..ROWS - 4) {
            for (c in 0 until COLS) {
                score += scoreWindow(
                    board[indexOf(r, c)],
                    board[indexOf(r + 1, c)],
                    board[indexOf(r + 2, c)],
                    board[indexOf(r + 3, c)],
                    aiDisc,
                    humanDisc,
                )
            }
        }
        for (r in 0..ROWS - 4) {
            for (c in 0..COLS - 4) {
                score += scoreWindow(
                    board[indexOf(r, c)],
                    board[indexOf(r + 1, c + 1)],
                    board[indexOf(r + 2, c + 2)],
                    board[indexOf(r + 3, c + 3)],
                    aiDisc,
                    humanDisc,
                )
            }
        }
        for (r in 3 until ROWS) {
            for (c in 0..COLS - 4) {
                score += scoreWindow(
                    board[indexOf(r, c)],
                    board[indexOf(r - 1, c + 1)],
                    board[indexOf(r - 2, c + 2)],
                    board[indexOf(r - 3, c + 3)],
                    aiDisc,
                    humanDisc,
                )
            }
        }
        return score
    }

    private fun scoreWindow(
        c0: DiscColor?,
        c1: DiscColor?,
        c2: DiscColor?,
        c3: DiscColor?,
        ai: DiscColor,
        human: DiscColor,
    ): Int {
        var aiCount = 0
        var humanCount = 0
        var emptyCount = 0
        for (cell in arrayOf(c0, c1, c2, c3)) {
            when (cell) {
                ai -> aiCount++
                human -> humanCount++
                null -> emptyCount++
                else -> Unit
            }
        }
        return when {
            aiCount == 4 -> 500
            aiCount == 3 && emptyCount == 1 -> 15
            aiCount == 2 && emptyCount == 2 -> 4
            humanCount == 3 && emptyCount == 1 -> -18
            humanCount == 2 && emptyCount == 2 -> -3
            else -> 0
        }
    }
}
