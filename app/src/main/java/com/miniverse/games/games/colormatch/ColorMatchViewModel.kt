package com.miniverse.games.games.colormatch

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

class ColorMatchViewModel(
    private val scoreRepository: ScoreRepository,
    private val soundManager: SoundManager,
) : ViewModel() {

    private var sessionStartMs = System.currentTimeMillis()

    private val _uiState = MutableStateFlow(
        ColorMatchUiState(prompt = ColorMatchLogic.nextPrompt())
    )
    val uiState: StateFlow<ColorMatchUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            scoreRepository.getBestScore(MiniGameIds.COLOR_MATCH).collect { best ->
                _uiState.update { it.copy(bestScore = best) }
            }
        }
    }

    fun onFrame(dt: Float) {
        val state = _uiState.value
        if (state.isPaused || state.isGameOver) return

        val remaining = (state.timeRemainingSec - dt).coerceAtLeast(0f)
        if (remaining <= 0f) {
            endGame("Time's up!")
        } else {
            _uiState.update { it.copy(timeRemainingSec = remaining) }
        }
    }

    fun submitAnswer(playerSaysMatch: Boolean) {
        val state = _uiState.value
        if (state.isPaused || state.isGameOver) return

        if (playerSaysMatch == state.prompt.isMatch) {
            val nextScore = state.score + 1
            val nextDuration = ColorMatchLogic.durationForScore(nextScore)
            soundManager.play(SoundEffect.POP)
            soundManager.haptic(HapticType.LIGHT)

            _uiState.update {
                it.copy(
                    prompt = ColorMatchLogic.nextPrompt(),
                    score = nextScore,
                    streak = it.streak + 1,
                    maxTimeSec = nextDuration,
                    timeRemainingSec = nextDuration,
                )
            }
            viewModelScope.launch {
                val isNew = scoreRepository.saveBestScore(MiniGameIds.COLOR_MATCH, nextScore)
                if (isNew) _uiState.update { it.copy(isNewBest = true) }
            }
        } else {
            endGame("Wrong match!")
        }
    }

    private fun endGame(reason: String) {
        val finalScore = _uiState.value.score
        soundManager.play(SoundEffect.GAME_OVER)
        soundManager.haptic(HapticType.ERROR)
        val elapsed = (System.currentTimeMillis() - sessionStartMs).coerceAtLeast(1000L)
        _uiState.update {
            it.copy(
                timeRemainingSec = 0f,
                endReason = reason,
                isGameOver = true,
            )
        }
        viewModelScope.launch {
            val isNew = scoreRepository.recordGameResult(
                gameId = MiniGameIds.COLOR_MATCH,
                score = finalScore,
                durationMillis = elapsed,
            )
            if (isNew) _uiState.update { it.copy(isNewBest = true) }
        }
    }

    fun restart() {
        sessionStartMs = System.currentTimeMillis()
        _uiState.update {
            ColorMatchUiState(
                prompt = ColorMatchLogic.nextPrompt(),
                bestScore = it.bestScore,
            )
        }
    }

    fun pauseGame() {
        val elapsed = (System.currentTimeMillis() - sessionStartMs).coerceAtLeast(0L)
        sessionStartMs = System.currentTimeMillis()
        _uiState.update { it.copy(isPaused = true) }
        viewModelScope.launch {
            scoreRepository.addPlayTime(MiniGameIds.COLOR_MATCH, elapsed)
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
            return ColorMatchViewModel(scoreRepository, soundManager) as T
        }
    }
}
