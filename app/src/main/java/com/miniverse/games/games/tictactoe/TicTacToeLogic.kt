package com.miniverse.games.games.tictactoe

import kotlin.random.Random

/**
 * Pure Kotlin Tic Tac Toe engine with win/draw detection and alpha-beta Minimax AI.
 */
object TicTacToeLogic {

    private val winPatterns = listOf(
        listOf(0, 1, 2),
        listOf(3, 4, 5),
        listOf(6, 7, 8),
        listOf(0, 3, 6),
        listOf(1, 4, 7),
        listOf(2, 5, 8),
        listOf(0, 4, 8),
        listOf(2, 4, 6),
    )

    data class WinResult(
        val winner: PlayerMark,
        val cells: List<Int>,
    )

    fun checkWinner(board: List<PlayerMark?>): WinResult? {
        for (pattern in winPatterns) {
            val a = board[pattern[0]]
            if (a != null && a == board[pattern[1]] && a == board[pattern[2]]) {
                return WinResult(winner = a, cells = pattern)
            }
        }
        return null
    }

    fun isBoardFull(board: List<PlayerMark?>): Boolean = board.none { it == null }

    fun availableMoves(board: List<PlayerMark?>): List<Int> {
        val moves = ArrayList<Int>(9)
        for (i in board.indices) {
            if (board[i] == null) moves.add(i)
        }
        return moves
    }

    fun chooseCpuMove(
        board: List<PlayerMark?>,
        aiMark: PlayerMark,
        difficulty: CpuDifficulty,
        random: Random = Random.Default,
    ): Int? {
        val moves = availableMoves(board)
        if (moves.isEmpty()) return null

        return when (difficulty) {
            CpuDifficulty.EASY -> moves[random.nextInt(moves.size)]
            CpuDifficulty.MEDIUM -> {
                if (random.nextFloat() < 0.65f) {
                    bestMinimaxMove(board, aiMark)
                } else {
                    moves[random.nextInt(moves.size)]
                }
            }
            CpuDifficulty.HARD -> bestMinimaxMove(board, aiMark)
        }
    }

    /**
     * Returns the optimal move index using Minimax with Alpha-Beta pruning.
     * Guaranteed unbeatable when playing optimally.
     */
    fun bestMinimaxMove(board: List<PlayerMark?>, aiMark: PlayerMark): Int? {
        val moves = availableMoves(board)
        if (moves.isEmpty()) return null
        // Fast opening optimization on an empty 3x3 board: center is optimal
        if (moves.size == 9) return 4

        val mutable = board.toMutableList()
        var bestScore = Int.MIN_VALUE
        var bestIndex = moves.first()
        val humanMark = aiMark.opponent()

        for (move in moves) {
            mutable[move] = aiMark
            val score = minimax(
                board = mutable,
                depth = 0,
                isMaximizing = false,
                aiMark = aiMark,
                humanMark = humanMark,
                alpha = Int.MIN_VALUE,
                beta = Int.MAX_VALUE,
            )
            mutable[move] = null
            if (score > bestScore) {
                bestScore = score
                bestIndex = move
            }
        }
        return bestIndex
    }

    private fun minimax(
        board: MutableList<PlayerMark?>,
        depth: Int,
        isMaximizing: Boolean,
        aiMark: PlayerMark,
        humanMark: PlayerMark,
        alpha: Int,
        beta: Int,
    ): Int {
        val win = checkWinner(board)
        if (win != null) {
            return if (win.winner == aiMark) 10 - depth else depth - 10
        }
        if (isBoardFull(board)) return 0

        var a = alpha
        var b = beta

        if (isMaximizing) {
            var best = Int.MIN_VALUE
            for (i in board.indices) {
                if (board[i] == null) {
                    board[i] = aiMark
                    val score = minimax(board, depth + 1, false, aiMark, humanMark, a, b)
                    board[i] = null
                    if (score > best) best = score
                    if (best > a) a = best
                    if (b <= a) break
                }
            }
            return best
        } else {
            var best = Int.MAX_VALUE
            for (i in board.indices) {
                if (board[i] == null) {
                    board[i] = humanMark
                    val score = minimax(board, depth + 1, true, aiMark, humanMark, a, b)
                    board[i] = null
                    if (score < best) best = score
                    if (best < b) b = best
                    if (b <= a) break
                }
            }
            return best
        }
    }
}
