package com.miniverse.games.games.skyhop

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

class SkyHopViewModel(
    private val scoreRepository: ScoreRepository,
    private val soundManager: SoundManager,
) : ViewModel() {

    private var nextPipeId = 1
    private var accumulator = 0f
    private var sessionStartMs = System.currentTimeMillis()

    private val _uiState = MutableStateFlow(SkyHopUiState())
    val uiState: StateFlow<SkyHopUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            scoreRepository.getBestScore(MiniGameIds.SKY_HOP).collect { best ->
                _uiState.update { it.copy(bestScore = best) }
            }
        }
    }

    fun flap() {
        val state = _uiState.value
        if (state.isPaused || state.isGameOver) return
        if (!state.isStarted) {
            sessionStartMs = System.currentTimeMillis()
        }
        soundManager.play(SoundEffect.FLIP)
        soundManager.haptic(HapticType.LIGHT)
        _uiState.update {
            it.copy(
                isStarted = true,
                birdVelocityY = SkyHopLogic.FLAP_VELOCITY,
                birdRotationDeg = -24f,
            )
        }
    }

    fun onFrame(frameDt: Float) {
        var state = _uiState.value
        if (state.isPaused || state.isGameOver) return

        val fixedDt = 1f / 120f
        accumulator = (accumulator + frameDt).coerceAtMost(0.05f)
        var scored = false
        var crashed = false

        while (accumulator >= fixedDt) {
            accumulator -= fixedDt
            val res = SkyHopLogic.step(
                current = state,
                dt = fixedDt,
                nextPipeId = { nextPipeId++ },
            )
            state = res.state
            for (event in res.events) {
                when (event) {
                    SkyHopLogic.Event.Scored -> scored = true
                    SkyHopLogic.Event.Crashed -> crashed = true
                }
            }
            if (crashed) break
        }

        _uiState.value = state

        if (scored) {
            soundManager.play(SoundEffect.POP)
            soundManager.haptic(HapticType.LIGHT)
            val latestScore = state.score
            viewModelScope.launch {
                val isNew = scoreRepository.saveBestScore(MiniGameIds.SKY_HOP, latestScore)
                if (isNew) _uiState.update { it.copy(isNewBest = true) }
            }
        }
        if (crashed) {
            soundManager.play(SoundEffect.GAME_OVER)
            soundManager.haptic(HapticType.ERROR)
            val elapsed = (System.currentTimeMillis() - sessionStartMs).coerceAtLeast(1000L)
            viewModelScope.launch {
                val isNew = scoreRepository.recordGameResult(
                    gameId = MiniGameIds.SKY_HOP,
                    score = state.score,
                    durationMillis = elapsed,
                )
                if (isNew) _uiState.update { it.copy(isNewBest = true) }
            }
        }
    }

    fun restart() {
        accumulator = 0f
        nextPipeId = 1
        sessionStartMs = System.currentTimeMillis()
        _uiState.update { SkyHopUiState(bestScore = it.bestScore) }
    }

    fun pauseGame() {
        val elapsed = (System.currentTimeMillis() - sessionStartMs).coerceAtLeast(0L)
        sessionStartMs = System.currentTimeMillis()
        _uiState.update { it.copy(isPaused = true) }
        viewModelScope.launch {
            scoreRepository.addPlayTime(MiniGameIds.SKY_HOP, elapsed)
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
            return SkyHopViewModel(scoreRepository, soundManager) as T
        }
    }
}
