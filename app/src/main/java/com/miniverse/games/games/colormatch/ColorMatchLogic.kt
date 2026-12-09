package com.miniverse.games.games.colormatch

import kotlin.random.Random

/**
 * Pure Kotlin Stroop prompt generator and dynamic timer logic for Color Match.
 */
object ColorMatchLogic {

    fun durationForScore(score: Int): Float {
        return (3.2f - score * 0.055f).coerceAtLeast(1.05f)
    }

    fun nextPrompt(random: Random = Random.Default): ColorPrompt {
        val colors = NamedColor.entries
        val word = colors[random.nextInt(colors.size)]
        val shouldMatch = random.nextBoolean()
        val ink = if (shouldMatch) {
            word
        } else {
            val others = colors.filter { it != word }
            others[random.nextInt(others.size)]
        }
        return ColorPrompt(word = word, ink = ink)
    }
}
