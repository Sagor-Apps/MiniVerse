package com.miniverse.games.games.skyhop

import kotlin.random.Random

/**
 * Pure Kotlin frame-rate-independent physics and obstacle generator for Sky Hop.
 */
object SkyHopLogic {

    const val BIRD_X = 0.25f
    const val BIRD_RADIUS = 0.030f
    const val GROUND_Y = 0.92f
    const val GRAVITY = 2.15f
    const val FLAP_VELOCITY = -0.76f
    const val MAX_FALL_SPEED = 1.20f
    const val PIPE_SPACING = 0.56f

    sealed interface Event {
        data object Scored : Event
        data object Crashed : Event
    }

    data class StepResult(
        val state: SkyHopUiState,
        val events: List<Event>,
    )

    fun pipeSpeed(score: Int): Float = (0.34f + score * 0.0055f).coerceAtMost(0.56f)

    fun gapHeightForScore(score: Int): Float = (0.285f - score * 0.0022f).coerceAtLeast(0.195f)

    fun step(
        current: SkyHopUiState,
        dt: Float,
        nextPipeId: () -> Int,
        random: Random = Random.Default,
    ): StepResult {
        if (!current.isStarted) {
            // Gentle idle hover
            val scroll = (current.parallaxOffset + 0.12f * dt) % 10f
            return StepResult(current.copy(parallaxOffset = scroll), emptyList())
        }

        val speed = pipeSpeed(current.score)
        val nextVel = (current.birdVelocityY + GRAVITY * dt).coerceAtMost(MAX_FALL_SPEED)
        val nextBirdY = current.birdY + nextVel * dt
        val rotation = ((nextVel / MAX_FALL_SPEED) * 65f).coerceIn(-28f, 72f)
        val nextParallax = (current.parallaxOffset + speed * dt) % 100f

        val events = mutableListOf<Event>()
        var score = current.score

        val updatedPipes = ArrayList<SkyPipe>(current.pipes.size + 1)
        for (pipe in current.pipes) {
            val movedX = pipe.x - speed * dt
            if (movedX + pipe.width < -0.05f) continue

            val justPassed = !pipe.passed && (movedX + pipe.width * 0.5f < BIRD_X)
            if (justPassed) {
                score += 1
                events.add(Event.Scored)
            }
            updatedPipes.add(pipe.copy(x = movedX, passed = pipe.passed || justPassed))
        }

        val rightmostX = updatedPipes.maxOfOrNull { it.x } ?: 0.55f
        if (updatedPipes.isEmpty() || rightmostX <= 1.05f - PIPE_SPACING) {
            val spawnX = if (updatedPipes.isEmpty()) 1.10f else rightmostX + PIPE_SPACING
            val gapH = gapHeightForScore(score)
            val minCenter = 0.14f + gapH / 2f
            val maxCenter = (GROUND_Y - 0.12f) - gapH / 2f
            val center = minCenter + random.nextFloat() * (maxCenter - minCenter).coerceAtLeast(0.05f)
            updatedPipes.add(
                SkyPipe(
                    id = nextPipeId(),
                    x = spawnX,
                    gapCenterY = center,
                    gapHeight = gapH,
                )
            )
        }

        // Collision checks (ceiling/ground + pipes)
        val hitBounds = nextBirdY - BIRD_RADIUS < 0f || nextBirdY + BIRD_RADIUS >= GROUND_Y
        val hitPipe = updatedPipes.any { pipe ->
            val withinX = BIRD_X + BIRD_RADIUS * 0.85f > pipe.x &&
                BIRD_X - BIRD_RADIUS * 0.85f < pipe.x + pipe.width
            if (!withinX) return@any false
            val gapTop = pipe.gapCenterY - pipe.gapHeight / 2f
            val gapBottom = pipe.gapCenterY + pipe.gapHeight / 2f
            (nextBirdY - BIRD_RADIUS * 0.85f < gapTop) ||
                (nextBirdY + BIRD_RADIUS * 0.85f > gapBottom)
        }

        if (hitBounds || hitPipe) {
            events.add(Event.Crashed)
            return StepResult(
                state = current.copy(
                    birdY = nextBirdY.coerceIn(BIRD_RADIUS, GROUND_Y - BIRD_RADIUS),
                    birdVelocityY = nextVel,
                    birdRotationDeg = rotation,
                    pipes = updatedPipes,
                    parallaxOffset = nextParallax,
                    score = score,
                    isGameOver = true,
                ),
                events = events,
            )
        }

        return StepResult(
            state = current.copy(
                birdY = nextBirdY,
                birdVelocityY = nextVel,
                birdRotationDeg = rotation,
                pipes = updatedPipes,
                parallaxOffset = nextParallax,
                score = score,
            ),
            events = events,
        )
    }
}
