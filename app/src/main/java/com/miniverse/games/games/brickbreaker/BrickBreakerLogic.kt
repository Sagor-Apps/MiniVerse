package com.miniverse.games.games.brickbreaker

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

/**
 * Pure Kotlin normalized-coordinate physics and 5-level builder for Brick Breaker.
 */
object BrickBreakerLogic {

    const val TOTAL_LEVELS = 5
    const val DEFAULT_PADDLE_WIDTH = 0.24f
    const val WIDE_PADDLE_WIDTH = 0.36f
    const val PADDLE_HEIGHT = 0.024f

    sealed interface PhysicsEvent {
        data object PaddleBounce : PhysicsEvent
        data object WallBounce : PhysicsEvent
        data object BrickHit : PhysicsEvent
        data object BrickDestroyed : PhysicsEvent
        data class PowerUpCollected(val type: PowerUpType) : PhysicsEvent
        data object LifeLost : PhysicsEvent
        data object LevelCleared : PhysicsEvent
    }

    data class StepOutput(
        val state: BrickBreakerUiState,
        val events: List<PhysicsEvent>,
    )

    fun createLevel(level: Int): List<Brick> {
        val cols = 7
        val rows = when (level) {
            1 -> 4
            2 -> 5
            3 -> 5
            4 -> 6
            else -> 6
        }
        val sideMargin = 0.045f
        val topMargin = 0.08f
        val gap = 0.012f
        val brickW = (1f - sideMargin * 2f - gap * (cols - 1)) / cols
        val brickH = 0.040f

        val bricks = ArrayList<Brick>(rows * cols)
        var nextId = 1
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val include = when (level) {
                    1 -> true
                    2 -> (r + c) % 2 == 0 || r < 2
                    3 -> c != 3 || r % 2 == 0
                    4 -> !(r in 2..3 && c in 2..4)
                    else -> true
                }
                if (!include) continue

                val hp = when (level) {
                    1 -> if (r == 0) 2 else 1
                    2 -> if (r <= 1) 2 else 1
                    3 -> if (r == 0) 3 else if (r <= 2) 2 else 1
                    4 -> if (r <= 1) 3 else if (r <= 3) 2 else 1
                    else -> if (r <= 2) 3 else 2
                }

                bricks.add(
                    Brick(
                        id = nextId++,
                        row = r,
                        col = c,
                        left = sideMargin + c * (brickW + gap),
                        top = topMargin + r * (brickH + gap),
                        width = brickW,
                        height = brickH,
                        hitPoints = hp,
                        maxHitPoints = hp,
                        colorIndex = (r + level - 1) % 6,
                    )
                )
            }
        }
        return bricks
    }

    fun baseBallSpeed(level: Int): Float = 0.72f + (level - 1) * 0.075f

    fun stepPhysics(
        current: BrickBreakerUiState,
        dt: Float,
        nextPowerUpId: () -> Int,
        random: Random = Random.Default,
    ): StepOutput {
        val events = mutableListOf<PhysicsEvent>()

        var wideTimer = (current.widePaddleRemainingSec - dt).coerceAtLeast(0f)
        var slowTimer = (current.slowBallRemainingSec - dt).coerceAtLeast(0f)
        val paddleWidth = if (wideTimer > 0f) WIDE_PADDLE_WIDTH else DEFAULT_PADDLE_WIDTH

        if (!current.ballLaunched) {
            val restingX = current.paddleX.coerceIn(paddleWidth / 2f, 1f - paddleWidth / 2f)
            return StepOutput(
                state = current.copy(
                    paddleX = restingX,
                    paddleWidth = paddleWidth,
                    ballX = restingX,
                    ballY = current.paddleY - PADDLE_HEIGHT / 2f - current.ballRadius - 0.002f,
                    widePaddleRemainingSec = wideTimer,
                    slowBallRemainingSec = slowTimer,
                ),
                events = emptyList(),
            )
        }

        val speedScale = if (slowTimer > 0f) 0.72f else 1f
        val targetSpeed = baseBallSpeed(current.level) * speedScale

        // Normalize velocity to target speed
        val currentMag = hypot(current.ballVx, current.ballVy).coerceAtLeast(0.001f)
        var vx = (current.ballVx / currentMag) * targetSpeed
        var vy = (current.ballVy / currentMag) * targetSpeed

        var bx = current.ballX + vx * dt
        var by = current.ballY + vy * dt
        val r = current.ballRadius

        // Wall collisions
        if (bx - r < 0f) {
            bx = r
            vx = kotlin.math.abs(vx)
            events.add(PhysicsEvent.WallBounce)
        } else if (bx + r > 1f) {
            bx = 1f - r
            vx = -kotlin.math.abs(vx)
            events.add(PhysicsEvent.WallBounce)
        }

        if (by - r < 0f) {
            by = r
            vy = kotlin.math.abs(vy)
            events.add(PhysicsEvent.WallBounce)
        }

        // Paddle collision (when moving downward)
        val paddleTop = current.paddleY - PADDLE_HEIGHT / 2f
        val paddleLeft = current.paddleX - paddleWidth / 2f
        val paddleRight = current.paddleX + paddleWidth / 2f

        if (vy > 0f &&
            by + r >= paddleTop &&
            by - r <= current.paddleY + PADDLE_HEIGHT / 2f &&
            bx + r >= paddleLeft &&
            bx - r <= paddleRight
        ) {
            val hitOffset = ((bx - current.paddleX) / (paddleWidth / 2f)).coerceIn(-1f, 1f)
            val maxBounceAngle = (62.0 * PI / 180.0).toFloat()
            val angle = hitOffset * maxBounceAngle
            vx = targetSpeed * sin(angle)
            vy = -targetSpeed * cos(angle)
            by = paddleTop - r - 0.001f
            events.add(PhysicsEvent.PaddleBounce)
        }

        // Brick collisions
        var score = current.score
        val remainingBricks = ArrayList<Brick>(current.bricks.size)
        val spawnedPowerUps = current.powerUps.toMutableList()
        var brickBounced = false

        for (brick in current.bricks) {
            if (!brickBounced && circleIntersectsRect(bx, by, r, brick)) {
                brickBounced = true
                val overlapLeft = (bx + r) - brick.left
                val overlapRight = (brick.left + brick.width) - (bx - r)
                val overlapTop = (by + r) - brick.top
                val overlapBottom = (brick.top + brick.height) - (by - r)
                val minOverlapX = minOf(overlapLeft, overlapRight)
                val minOverlapY = minOf(overlapTop, overlapBottom)

                if (minOverlapX < minOverlapY) {
                    vx = -vx
                } else {
                    vy = -vy
                }

                val newHp = brick.hitPoints - 1
                if (newHp <= 0) {
                    score += 25 * brick.maxHitPoints
                    events.add(PhysicsEvent.BrickDestroyed)
                    if (random.nextFloat() < 0.22f) {
                        val type = PowerUpType.entries[random.nextInt(PowerUpType.entries.size)]
                        spawnedPowerUps.add(
                            FallingPowerUp(
                                id = nextPowerUpId(),
                                type = type,
                                x = brick.left + brick.width / 2f,
                                y = brick.top + brick.height / 2f,
                            )
                        )
                    }
                } else {
                    score += 10
                    remainingBricks.add(brick.copy(hitPoints = newHp))
                    events.add(PhysicsEvent.BrickHit)
                }
            } else {
                remainingBricks.add(brick)
            }
        }

        // Update falling power-ups
        var lives = current.lives
        var updatedPaddleWidth = paddleWidth
        val activePowerUps = ArrayList<FallingPowerUp>(spawnedPowerUps.size)

        for (pu in spawnedPowerUps) {
            val nextPuY = pu.y + 0.30f * dt
            val caught = nextPuY + pu.radius >= paddleTop &&
                nextPuY - pu.radius <= current.paddleY + PADDLE_HEIGHT / 2f &&
                pu.x + pu.radius >= paddleLeft &&
                pu.x - pu.radius <= paddleRight

            if (caught) {
                events.add(PhysicsEvent.PowerUpCollected(pu.type))
                when (pu.type) {
                    PowerUpType.WIDE_PADDLE -> {
                        wideTimer = 10f
                        updatedPaddleWidth = WIDE_PADDLE_WIDTH
                    }
                    PowerUpType.SLOW_BALL -> {
                        slowTimer = 8f
                    }
                    PowerUpType.EXTRA_LIFE -> {
                        lives = (lives + 1).coerceAtMost(5)
                    }
                }
            } else if (nextPuY - pu.radius <= 1.02f) {
                activePowerUps.add(pu.copy(y = nextPuY))
            }
        }

        // Check level clear
        if (remainingBricks.isEmpty()) {
            events.add(PhysicsEvent.LevelCleared)
            return StepOutput(
                state = current.copy(
                    score = score + 150 * current.level,
                    bricks = emptyList(),
                    powerUps = emptyList(),
                    lives = lives,
                ),
                events = events,
            )
        }

        // Check bottom miss
        if (by - r > 1.02f) {
            lives -= 1
            events.add(PhysicsEvent.LifeLost)
            if (lives <= 0) {
                return StepOutput(
                    state = current.copy(
                        score = score,
                        lives = 0,
                        bricks = remainingBricks,
                        powerUps = emptyList(),
                        isGameOver = true,
                    ),
                    events = events,
                )
            } else {
                val resetPaddleX = current.paddleX.coerceIn(DEFAULT_PADDLE_WIDTH / 2f, 1f - DEFAULT_PADDLE_WIDTH / 2f)
                return StepOutput(
                    state = current.copy(
                        score = score,
                        lives = lives,
                        paddleX = resetPaddleX,
                        paddleWidth = DEFAULT_PADDLE_WIDTH,
                        ballX = resetPaddleX,
                        ballY = current.paddleY - PADDLE_HEIGHT / 2f - r - 0.002f,
                        ballVx = baseBallSpeed(current.level) * 0.45f,
                        ballVy = -baseBallSpeed(current.level) * 0.89f,
                        ballLaunched = false,
                        bricks = remainingBricks,
                        powerUps = emptyList(),
                        widePaddleRemainingSec = 0f,
                        slowBallRemainingSec = 0f,
                    ),
                    events = events,
                )
            }
        }

        return StepOutput(
            state = current.copy(
                score = score,
                lives = lives,
                paddleWidth = updatedPaddleWidth,
                ballX = bx,
                ballY = by,
                ballVx = vx,
                ballVy = vy,
                bricks = remainingBricks,
                powerUps = activePowerUps,
                widePaddleRemainingSec = wideTimer,
                slowBallRemainingSec = slowTimer,
            ),
            events = events,
        )
    }

    private fun circleIntersectsRect(cx: Float, cy: Float, radius: Float, rect: Brick): Boolean {
        val closestX = cx.coerceIn(rect.left, rect.left + rect.width)
        val closestY = cy.coerceIn(rect.top, rect.top + rect.height)
        val dx = cx - closestX
        val dy = cy - closestY
        return (dx * dx + dy * dy) <= (radius * radius)
    }
}
