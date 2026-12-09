package com.miniverse.games.games.reactiontest

import kotlin.random.Random

/**
 * Pure Kotlin rating classifier, delay generator, and average calculator for Reaction Test.
 */
object ReactionTestLogic {

    const val TOTAL_ATTEMPTS = 5

    fun randomDelayMillis(random: Random = Random.Default): Long {
        return 1300L + random.nextLong(2600L)
    }

    fun computeAverage(attempts: List<Int>): Int {
        if (attempts.isEmpty()) return 0
        return attempts.sum() / attempts.size
    }

    fun ratingLabel(ms: Int): String = when {
        ms <= 0 -> "--"
        ms < 200 -> "Lightning"
        ms < 260 -> "Quick"
        ms < 340 -> "Average"
        else -> "Slow"
    }
}
