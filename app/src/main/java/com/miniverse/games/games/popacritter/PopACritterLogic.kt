package com.miniverse.games.games.popacritter

import kotlin.random.Random

/**
 * Pure Kotlin timing, spawning, and combo scoring engine for Pop-a-Critter.
 */
object PopACritterLogic {

    const val ROUND_DURATION_SEC = 45f

    data class TapOutcome(
        val state: PopACritterUiState,
        val hitKind: CritterKind?,
        val missedHole: Boolean,
    )

    fun critterLifetime(elapsedSec: Float): Float {
        val progress = (elapsedSec / ROUND_DURATION_SEC).coerceIn(0f, 1f)
        return (1.25f - progress * 0.62f).coerceAtLeast(0.58f)
    }

    fun spawnInterval(elapsedSec: Float, random: Random = Random.Default): Float {
        val progress = (elapsedSec / ROUND_DURATION_SEC).coerceIn(0f, 1f)
        val base = (0.72f - progress * 0.36f).coerceAtLeast(0.32f)
        return base + random.nextFloat() * 0.18f
    }

    fun step(
        current: PopACritterUiState,
        dt: Float,
        random: Random = Random.Default,
    ): PopACritterUiState {
        if (current.isPaused || current.isGameOver) return current

        val nextTime = (current.timeRemainingSec - dt).coerceAtLeast(0f)
        val elapsed = ROUND_DURATION_SEC - nextTime

        var updatedSlots = current.slots.map { slot ->
            val nextHitFlash = (slot.hitFlashSec - dt).coerceAtLeast(0f)
            if (slot.activeKind != null) {
                val rem = (slot.remainingSec - dt).coerceAtLeast(0f)
                if (rem <= 0f) {
                    slot.copy(activeKind = null, remainingSec = 0f, hitFlashSec = nextHitFlash)
                } else {
                    slot.copy(remainingSec = rem, hitFlashSec = nextHitFlash)
                }
            } else {
                slot.copy(hitFlashSec = nextHitFlash)
            }
        }

        if (nextTime <= 0f) {
            return current.copy(
                slots = updatedSlots,
                timeRemainingSec = 0f,
                isGameOver = true,
            )
        }

        var cooldown = current.spawnCooldownSec - dt
        if (cooldown <= 0f) {
            val emptyIndices = updatedSlots.indices.filter { updatedSlots[it].activeKind == null }
            if (emptyIndices.isNotEmpty()) {
                val chosenIdx = emptyIndices[random.nextInt(emptyIndices.size)]
                val roll = random.nextFloat()
                val kind = when {
                    roll < 0.22f -> CritterKind.PENALTY
                    roll < 0.36f -> CritterKind.GOLDEN
                    else -> CritterKind.FRIENDLY
                }
                val lifetime = critterLifetime(elapsed) * if (kind == CritterKind.GOLDEN) 0.80f else 1f
                updatedSlots = updatedSlots.toMutableList().apply {
                    this[chosenIdx] = this[chosenIdx].copy(
                        activeKind = kind,
                        remainingSec = lifetime,
                        totalSec = lifetime,
                    )
                }
            }
            cooldown = spawnInterval(elapsed, random)
        }

        return current.copy(
            slots = updatedSlots,
            timeRemainingSec = nextTime,
            spawnCooldownSec = cooldown,
        )
    }

    fun tapSlot(current: PopACritterUiState, index: Int): TapOutcome {
        if (current.isPaused || current.isGameOver) return TapOutcome(current, null, false)
        val slot = current.slots.getOrNull(index) ?: return TapOutcome(current, null, false)
        val kind = slot.activeKind

        if (kind == null) {
            return TapOutcome(
                state = current.copy(combo = 0, multiplier = 1),
                hitKind = null,
                missedHole = true,
            )
        }

        val updatedSlots = current.slots.toMutableList().apply {
            this[index] = slot.copy(activeKind = null, remainingSec = 0f, hitFlashSec = 0.22f)
        }

        return when (kind) {
            CritterKind.FRIENDLY, CritterKind.GOLDEN -> {
                val nextCombo = current.combo + 1
                val nextMult = (1 + nextCombo / 3).coerceAtMost(5)
                val basePoints = if (kind == CritterKind.GOLDEN) 25 else 10
                TapOutcome(
                    state = current.copy(
                        slots = updatedSlots,
                        score = current.score + basePoints * nextMult,
                        combo = nextCombo,
                        multiplier = nextMult,
                    ),
                    hitKind = kind,
                    missedHole = false,
                )
            }
            CritterKind.PENALTY -> {
                TapOutcome(
                    state = current.copy(
                        slots = updatedSlots,
                        score = (current.score - 20).coerceAtLeast(0),
                        combo = 0,
                        multiplier = 1,
                    ),
                    hitKind = kind,
                    missedHole = false,
                )
            }
        }
    }
}
