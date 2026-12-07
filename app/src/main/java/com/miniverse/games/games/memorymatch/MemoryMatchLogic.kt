package com.miniverse.games.games.memorymatch

import kotlin.random.Random

/**
 * Pure Kotlin deck builder and match rules for Memory Match.
 */
object MemoryMatchLogic {

    fun createDeck(
        difficulty: MemoryDifficulty,
        random: Random = Random.Default,
    ): List<MemoryCard> {
        val pairCount = difficulty.pairCount
        val symbols = (0 until pairCount).flatMap { symbolId ->
            listOf(symbolId, symbolId)
        }.shuffled(random)

        return symbols.mapIndexed { index, symbolId ->
            MemoryCard(id = index, symbolId = symbolId)
        }
    }

    fun isPairMatch(cards: List<MemoryCard>, firstIndex: Int, secondIndex: Int): Boolean {
        if (firstIndex == secondIndex) return false
        val first = cards.getOrNull(firstIndex) ?: return false
        val second = cards.getOrNull(secondIndex) ?: return false
        return first.symbolId == second.symbolId
    }

    fun allMatched(cards: List<MemoryCard>): Boolean {
        return cards.isNotEmpty() && cards.all { it.isMatched }
    }
}
