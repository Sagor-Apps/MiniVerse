package com.miniverse.games.games.snake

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

class SnakeViewModel(
    private val scoreRepository: ScoreRepository,
    private val soundManager: SoundManager,
) : ViewModel() {

    private val initialSnake = SnakeLogic.initialSnake()
    private val initialFood = SnakeLogic.spawnFood(initialSnake, SnakeLogic.DEFAULT_GRID_SIZE)
        ?: GridPoint(14, 9)

    private val _uiState = MutableStateFlow(
        SnakeUiState(
            snake = initialSnake,
            previousSnake = initialSnake,
            food = initialFood,
        )
    )
    val uiState: StateFlow<SnakeUiState> = _uiState.asStateFlow()

    private val directionQueue = ArrayDeque<SnakeDirection>(2)
    private var lastPlannedDirection: SnakeDirection = SnakeDirection.RIGHT
    private var accumulatorMs: Float = 0f
    private var sessionStartMs: Long = System.currentTimeMillis()

    init {
        viewModelScope.launch {
            scoreRepository.getBestScore(MiniGameIds.SNAKE).collect { best ->
                _uiState.update { it.copy(bestScore = best) }
            }
        }
        viewModelScope.launch {
            scoreRepository.observeSettings().collect { settings ->
                _uiState.update {
                    it.copy(
                        wrapWalls = settings.snakeWrapWalls,
                        showDpad = settings.snakeShowDpad,
                    )
                }
            }
        }
    }

    fun onDirectionInput(requested: SnakeDirection) {
        val state = _uiState.value
        if (state.isPaused || state.isGameOver) return

        val reference = directionQueue.lastOrNull() ?: lastPlannedDirection
        if (requested == reference || requested.isOpposite(reference)) return
        if (directionQueue.size < 2) {
            directionQueue.addLast(requested)
        }
    }

    /**
     * Driven from a Compose `withFrameNanos` loop so movement & interpolation stay locked
     * across 60Hz, 90Hz, and 120Hz displays.
     */
    fun onFrame(deltaSeconds: Float) {
        val state = _uiState.value
        if (state.isPaused || state.isGameOver) return

        val intervalMs = SnakeLogic.tickIntervalMs(state.score).toFloat()
        accumulatorMs += deltaSeconds * 1000f

        if (accumulatorMs >= intervalMs) {
            accumulatorMs -= intervalMs
            val nextDir = if (directionQueue.isNotEmpty()) {
                directionQueue.removeFirst()
            } else {
                state.direction
            }
            lastPlannedDirection = nextDir

            val result = SnakeLogic.step(
                snake = state.snake,
                direction = nextDir,
                food = state.food,
                gridSize = state.gridSize,
                wrapWalls = state.wrapWalls,
            )

            if (result.collided) {
                handleGameOver(state.score)
                return
            }

            val nextScore = if (result.ateFood) state.score + 10 else state.score
            if (result.ateFood) {
                soundManager.play(SoundEffect.EAT)
                soundManager.haptic(HapticType.MEDIUM)
                viewModelScope.launch {
                    val isNewBest = scoreRepository.saveBestScore(MiniGameIds.SNAKE, nextScore)
                    if (isNewBest) {
                        _uiState.update { it.copy(isNewBest = true) }
                    }
                }
            }

            _uiState.update {
                it.copy(
                    previousSnake = state.snake,
                    snake = result.nextSnake,
                    food = result.nextFood,
                    direction = nextDir,
                    score = nextScore,
                    tickProgress = (accumulatorMs / intervalMs).coerceIn(0f, 1f),
                )
            }
        } else {
            _uiState.update {
                it.copy(tickProgress = (accumulatorMs / intervalMs).coerceIn(0f, 1f))
            }
        }
    }

    private fun handleGameOver(finalScore: Int) {
        soundManager.play(SoundEffect.GAME_OVER)
        soundManager.haptic(HapticType.ERROR)
        val elapsed = (System.currentTimeMillis() - sessionStartMs).coerceAtLeast(1000L)
        _uiState.update { it.copy(isGameOver = true, tickProgress = 1f) }
        viewModelScope.launch {
            val isNewBest = scoreRepository.recordGameResult(
                gameId = MiniGameIds.SNAKE,
                score = finalScore,
                durationMillis = elapsed,
            )
            if (isNewBest) {
                _uiState.update { it.copy(isNewBest = true) }
            }
        }
    }

    fun restart() {
        val freshSnake = SnakeLogic.initialSnake()
        val freshFood = SnakeLogic.spawnFood(freshSnake, SnakeLogic.DEFAULT_GRID_SIZE)
            ?: GridPoint(14, 9)
        directionQueue.clear()
        lastPlannedDirection = SnakeDirection.RIGHT
        accumulatorMs = 0f
        sessionStartMs = System.currentTimeMillis()

        _uiState.update {
            SnakeUiState(
                snake = freshSnake,
                previousSnake = freshSnake,
                food = freshFood,
                bestScore = it.bestScore,
                wrapWalls = it.wrapWalls,
                showDpad = it.showDpad,
            )
        }
    }

    fun pauseGame() {
        val elapsed = (System.currentTimeMillis() - sessionStartMs).coerceAtLeast(0L)
        sessionStartMs = System.currentTimeMillis()
        _uiState.update { it.copy(isPaused = true) }
        viewModelScope.launch {
            scoreRepository.addPlayTime(MiniGameIds.SNAKE, elapsed)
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
            return SnakeViewModel(scoreRepository, soundManager) as T
        }
    }
}
