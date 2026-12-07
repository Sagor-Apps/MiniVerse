package com.miniverse.games.games.brickbreaker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.miniverse.games.core.audio.HapticType
import com.miniverse.games.core.audio.SoundEffect
import com.miniverse.games.core.audio.SoundManager
import com.miniverse.games.core.data.ScoreRepository
import com.miniverse.games.core.model.MiniGameIds
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class BrickBreakerViewModel(
    private val scoreRepository: ScoreRepository,
    private val soundManager: SoundManager,
) : ViewModel() {

    private var nextPowerUpId = 1
    private var sessionStartMs: Long = System.currentTimeMillis()
    private var accumulator: Float = 0f

    private val _uiState = MutableStateFlow(createInitialState())
    val uiState: StateFlow<BrickBreakerUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            scoreRepository.getBestScore(MiniGameIds.BRICK_BREAKER).collect { best ->
                _uiState.update { it.copy(bestScore = best) }
            }
        }
    }

    private fun createInitialState(bestScore: Int = 0): BrickBreakerUiState {
        val speed = BrickBreakerLogic.baseBallSpeed(1)
        return BrickBreakerUiState(
            level = 1,
            bestScore = bestScore,
            bricks = BrickBreakerLogic.createLevel(1),
            ballVx = speed * 0.45f,
            ballVy = -speed * 0.89f,
        )
    }

    fun movePaddleTo(normalizedX: Float) {
        val state = _uiState.value
        if (state.isPaused || state.isGameOver || state.isVictory) return
        val half = state.paddleWidth / 2f
        val clamped = normalizedX.coerceIn(half, 1f - half)
        _uiState.update {
            if (!it.ballLaunched) {
                it.copy(paddleX = clamped, ballX = clamped)
            } else {
                it.copy(paddleX = clamped)
            }
        }
    }

    fun launchBall() {
        val state = _uiState.value
        if (state.isPaused || state.isGameOver || state.isVictory || state.ballLaunched) return
        soundManager.play(SoundEffect.TAP)
        _uiState.update { it.copy(ballLaunched = true) }
    }

    /**
     * Fixed-timestep physics accumulator so gameplay runs identically on 60/90/120Hz displays.
     */
    fun onFrame(frameDt: Float) {
        var state = _uiState.value
        if (state.isPaused || state.isGameOver || state.isVictory) return

        val fixedDt = 1f / 120f
        accumulator = (accumulator + frameDt).coerceAtMost(0.06f)

        var leveledUp = false
        while (accumulator >= fixedDt) {
            accumulator -= fixedDt
            val output = BrickBreakerLogic.stepPhysics(
                current = state,
                dt = fixedDt,
                nextPowerUpId = { nextPowerUpId++ },
            )
            state = output.state

            for (event in output.events) {
                when (event) {
                    BrickBreakerLogic.PhysicsEvent.PaddleBounce -> {
                        soundManager.play(SoundEffect.BOUNCE)
                        soundManager.haptic(HapticType.LIGHT)
                    }
                    BrickBreakerLogic.PhysicsEvent.WallBounce -> {
                        soundManager.play(SoundEffect.TAP)
                    }
                    BrickBreakerLogic.PhysicsEvent.BrickHit -> {
                        soundManager.play(SoundEffect.BOUNCE)
                        soundManager.haptic(HapticType.LIGHT)
                    }
                    BrickBreakerLogic.PhysicsEvent.BrickDestroyed -> {
                        soundManager.play(SoundEffect.BRICK_BREAK)
                        soundManager.haptic(HapticType.MEDIUM)
                    }
                    is BrickBreakerLogic.PhysicsEvent.PowerUpCollected -> {
                        soundManager.play(SoundEffect.POWER_UP)
                        soundManager.haptic(HapticType.MEDIUM)
                    }
                    BrickBreakerLogic.PhysicsEvent.LifeLost -> {
                        soundManager.play(SoundEffect.GAME_OVER)
                        soundManager.haptic(HapticType.ERROR)
                    }
                    BrickBreakerLogic.PhysicsEvent.LevelCleared -> {
                        leveledUp = true
                    }
                }
            }

            if (leveledUp || state.isGameOver) break
        }

        if (leveledUp) {
            if (state.level >= BrickBreakerLogic.TOTAL_LEVELS) {
                state = state.copy(isVictory = true, ballLaunched = false)
                soundManager.play(SoundEffect.WIN)
                soundManager.haptic(HapticType.SUCCESS)
                recordFinalResult(state.score)
            } else {
                val nextLevel = state.level + 1
                val speed = BrickBreakerLogic.baseBallSpeed(nextLevel)
                state = state.copy(
                    level = nextLevel,
                    bricks = BrickBreakerLogic.createLevel(nextLevel),
                    powerUps = emptyList(),
                    paddleWidth = BrickBreakerLogic.DEFAULT_PADDLE_WIDTH,
                    ballX = state.paddleX,
                    ballY = state.paddleY - BrickBreakerLogic.PADDLE_HEIGHT / 2f - state.ballRadius - 0.002f,
                    ballVx = speed * 0.45f,
                    ballVy = -speed * 0.89f,
                    ballLaunched = false,
                    widePaddleRemainingSec = 0f,
                    slowBallRemainingSec = 0f,
                )
                soundManager.play(SoundEffect.WIN)
                soundManager.haptic(HapticType.SUCCESS)
            }
        } else if (state.isGameOver) {
            recordFinalResult(state.score)
        } else if (state.score > _uiState.value.score) {
            val latestScore = state.score
            viewModelScope.launch {
                val isNewBest = scoreRepository.saveBestScore(MiniGameIds.BRICK_BREAKER, latestScore)
                if (isNewBest) {
                    _uiState.update { it.copy(isNewBest = true) }
                }
            }
        }

        _uiState.value = state
    }

    private fun recordFinalResult(finalScore: Int) {
        val elapsed = (System.currentTimeMillis() - sessionStartMs).coerceAtLeast(1000L)
        viewModelScope.launch {
            val isNewBest = scoreRepository.recordGameResult(
                gameId = MiniGameIds.BRICK_BREAKER,
                score = finalScore,
                durationMillis = elapsed,
            )
            if (isNewBest) {
                _uiState.update { it.copy(isNewBest = true) }
            }
        }
    }

    fun restart() {
        accumulator = 0f
        sessionStartMs = System.currentTimeMillis()
        _uiState.update { createInitialState(bestScore = it.bestScore) }
    }

    fun pauseGame() {
        val elapsed = (System.currentTimeMillis() - sessionStartMs).coerceAtLeast(0L)
        sessionStartMs = System.currentTimeMillis()
        _uiState.update { it.copy(isPaused = true) }
        viewModelScope.launch {
            scoreRepository.addPlayTime(MiniGameIds.BRICK_BREAKER, elapsed)
        }
    }

    fun resumeGame() {
        sessionStartMs = System.currentTimeMillis()
        _uiState.update { it.copy(isPaused = false) }
    }

    class Factory(
        private val scoreRepository: ScoreRepository,
        private val soundManager: SoundManager,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return BrickBreakerViewModel(scoreRepository, soundManager) as T
        }
    }
}
