package com.miniverse.games.games.mathquiz

import kotlin.random.Random

/**
 * Pure Kotlin arithmetic question generator with streak-based scaling and 4 unique options.
 */
object MathQuizLogic {

    const val RUSH_DURATION_SEC = 60f

    fun generateQuestion(streak: Int, random: Random = Random.Default): MathQuestion {
        val tier = (streak / 4).coerceIn(0, 4)
        val op = when (tier) {
            0 -> random.nextInt(2) // +, -
            1 -> random.nextInt(3) // +, -, *
            else -> random.nextInt(4) // +, -, *, /
        }

        val maxAdd = 15 + tier * 18
        val (expr, answer) = when (op) {
            0 -> {
                val a = random.nextInt(2, maxAdd)
                val b = random.nextInt(2, maxAdd)
                "$a + $b" to (a + b)
            }
            1 -> {
                val a = random.nextInt(5, maxAdd + 10)
                val b = random.nextInt(1, a)
                "$a − $b" to (a - b)
            }
            2 -> {
                val maxMul = 6 + tier * 3
                val a = random.nextInt(2, maxMul)
                val b = random.nextInt(2, maxMul)
                "$a × $b" to (a * b)
            }
            else -> {
                val divisor = random.nextInt(2, 6 + tier * 2)
                val quotient = random.nextInt(2, 10 + tier * 3)
                val dividend = divisor * quotient
                "$dividend ÷ $divisor" to quotient
            }
        }

        val options = mutableSetOf(answer)
        while (options.size < 4) {
            val delta = listOf(-10, -5, -4, -3, -2, -1, 1, 2, 3, 4, 5, 10)[random.nextInt(12)]
            val candidate = (answer + delta).coerceAtLeast(0)
            options.add(candidate)
        }

        return MathQuestion(
            expression = expr,
            correctAnswer = answer,
            options = options.shuffled(random),
        )
    }

    fun pointsForAnswer(streakAfterHit: Int): Int {
        val bonus = ((streakAfterHit - 1) * 2).coerceAtMost(20)
        return 10 + bonus
    }
}
