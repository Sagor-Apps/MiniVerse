package com.miniverse.games.games.patternpulse

import kotlin.random.Random

/**
 * Pure Kotlin sequence generation and tempo scaling for Pattern Pulse.
 */
object PatternPulseLogic {

    const val PAD_COUNT = 4

    fun appendNextStep(sequence: List<Int>, random: Random = Random.Default): List<Int> {
        return sequence + random.nextInt(PAD_COUNT)
    }

    fun flashDurationMs(round: Int): Long {
        val tier = round / 3
        return (440L - tier * 55L).coerceAtLeast(190L)
    }

    fun gapDurationMs(round: Int): Long {
        val tier = round / 3
        return (170L - tier * 20L).coerceAtLeast(75L)
    }
}
