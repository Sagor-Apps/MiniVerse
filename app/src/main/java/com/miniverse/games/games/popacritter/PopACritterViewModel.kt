package com.miniverse.games.games.popacritter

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

class PopACritterViewModel(
    private val scoreRepository: ScoreRepository,
    private val soundManager: SoundManager,
) : ViewModel() {

    private var sessionStartMs = System.currentTimeMillis()
    private val _uiState = MutableStateFlow(PopACritterUiState())
    val uiState: StateFlow<PopACritterUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            scoreRepository.getBestScore(MiniGameIds.POP_A_CRITTER).collect { best ->
                _uiState.update { it.copy(bestScore = best) }
            }
        }
    }

    fun onFrame(dt: Float) {
        val current = _uiState.value
        if (current.isPaused || current.isGameOver) return

        val next = PopACritterLogic.step(current, dt)
        _uiState.value = next

        if (next.isGameOver && !current.isGameOver) {
            soundManager.play(SoundEffect.WIN)
            soundManager.haptic(HapticType.SUCCESS)
            val elapsed = (System.currentTimeMillis() - sessionStartMs).coerceAtLeast(1000L)
            viewModelScope.launch {
                val isNew = scoreRepository.recordGameResult(
                    gameId = MiniGameIds.POP_A_CRITTER,
                    score = next.score,
                    durationMillis = elapsed,
                )
                if (isNew) _uiState.update { it.copy(isNewBest = true) }
            }
        }
    }

    fun onTapSlot(index: Int) {
        val outcome = PopACritterLogic.tapSlot(_uiState.value, index)
        _uiState.value = outcome.state

        when (outcome.hitKind) {
            CritterKind.FRIENDLY -> {
                soundManager.play(SoundEffect.POP)
                soundManager.haptic(HapticType.LIGHT)
                checkBestScore(outcome.state.score)
            }
            CritterKind.GOLDEN -> {
                soundManager.play(SoundEffect.POWER_UP)
                soundManager.haptic(HapticType.MEDIUM)
                checkBestScore(outcome.state.score)
            }
            CritterKind.PENALTY -> {
                soundManager.play(SoundEffect.EXPLOSION)
                soundManager.haptic(HapticType.ERROR)
            }
            null -> {
                if (outcome.missedHole) {
                    soundManager.play(SoundEffect.TAP)
                }
            }
        }
    }

    private fun checkBestScore(score: Int) {
        viewModelScope.launch {
            val isNew = scoreRepository.saveBestScore(MiniGameIds.POP_A_CRITTER, score)
            if (isNew) _uiState.update { it.copy(isNewBest = true) }
        }
    }

    fun restart() {
        sessionStartMs = System.currentTimeMillis()
        _uiState.update { PopACritterUiState(bestScore = it.bestScore) }
    }

    fun pauseGame() {
        val elapsed = (System.currentTimeMillis() - sessionStartMs).coerceAtLeast(0L)
        sessionStartMs = System.currentTimeMillis()
        _uiState.update { it.copy(isPaused = true) }
        viewModelScope.launch {
            scoreRepository.addPlayTime(MiniGameIds.POP_A_CRITTER, elapsed)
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
            return PopACritterViewModel(scoreRepository, soundManager) as T
        }
    }
}
