package com.miniverse.games.games.reactiontest

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.miniverse.games.core.audio.HapticType
import com.miniverse.games.core.audio.SoundEffect
import com.miniverse.games.core.audio.SoundManager
import com.miniverse.games.core.data.ScoreRepository
import com.miniverse.games.core.model.MiniGameIds
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ReactionTestViewModel(
    private val scoreRepository: ScoreRepository,
    private val soundManager: SoundManager,
) : ViewModel() {

    private var waitJob: Job? = null
    private var goTimestampNanos: Long = 0L
    private var sessionStartMs: Long = System.currentTimeMillis()

    private val _uiState = MutableStateFlow(ReactionTestUiState())
    val uiState: StateFlow<ReactionTestUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            scoreRepository.getBestScore(MiniGameIds.REACTION_TEST).collect { best ->
                _uiState.update { it.copy(bestAverageMs = best) }
            }
        }
    }

    fun onPadTap() {
        val state = _uiState.value
        if (state.isPaused) return

        when (state.phase) {
            ReactionPhase.IDLE,
            ReactionPhase.TOO_EARLY,
            ReactionPhase.ATTEMPT_RESULT -> startWaiting()

            ReactionPhase.WAITING -> {
                waitJob?.cancel()
                soundManager.play(SoundEffect.GAME_OVER)
                soundManager.haptic(HapticType.ERROR)
                _uiState.update { it.copy(phase = ReactionPhase.TOO_EARLY) }
            }

            ReactionPhase.GO -> {
                val reactionMs = (((System.nanoTime() - goTimestampNanos) / 1_000_000L).toInt()).coerceAtLeast(1)
                val updatedAttempts = state.attemptsMs + reactionMs
                val isDone = updatedAttempts.size >= ReactionTestLogic.TOTAL_ATTEMPTS
                val avg = ReactionTestLogic.computeAverage(updatedAttempts)

                if (isDone) {
                    soundManager.play(SoundEffect.WIN)
                    soundManager.haptic(HapticType.SUCCESS)
                    val elapsed = (System.currentTimeMillis() - sessionStartMs).coerceAtLeast(1000L)
                    _uiState.update {
                        it.copy(
                            phase = ReactionPhase.ROUND_COMPLETE,
                            attemptsMs = updatedAttempts,
                            lastAttemptMs = reactionMs,
                            averageMs = avg,
                        )
                    }
                    viewModelScope.launch {
                        val isNew = scoreRepository.recordGameResult(
                            gameId = MiniGameIds.REACTION_TEST,
                            score = avg,
                            durationMillis = elapsed,
                            lowerIsBetter = true,
                        )
                        if (isNew) _uiState.update { it.copy(isNewBest = true) }
                    }
                } else {
                    soundManager.play(SoundEffect.POP)
                    soundManager.haptic(HapticType.MEDIUM)
                    _uiState.update {
                        it.copy(
                            phase = ReactionPhase.ATTEMPT_RESULT,
                            attemptsMs = updatedAttempts,
                            lastAttemptMs = reactionMs,
                            averageMs = avg,
                        )
                    }
                }
            }

            ReactionPhase.ROUND_COMPLETE -> Unit
        }
    }

    private fun startWaiting() {
        waitJob?.cancel()
        _uiState.update { it.copy(phase = ReactionPhase.WAITING) }
        waitJob = viewModelScope.launch {
            delay(ReactionTestLogic.randomDelayMillis())
            if (_uiState.value.isPaused) return@launch
            goTimestampNanos = System.nanoTime()
            soundManager.play(SoundEffect.TAP)
            soundManager.haptic(HapticType.LIGHT)
            _uiState.update { it.copy(phase = ReactionPhase.GO) }
        }
    }

    fun restart() {
        waitJob?.cancel()
        sessionStartMs = System.currentTimeMillis()
        _uiState.update { ReactionTestUiState(bestAverageMs = it.bestAverageMs) }
    }

    fun pauseGame() {
        waitJob?.cancel()
        _uiState.update {
            val safePhase = if (it.phase == ReactionPhase.WAITING || it.phase == ReactionPhase.GO) {
                ReactionPhase.IDLE
            } else {
                it.phase
            }
            it.copy(isPaused = true, phase = safePhase)
        }
    }

    fun resumeGame() {
        _uiState.update { it.copy(isPaused = false) }
    }

    class Factory(
        private val scoreRepository: ScoreRepository,
        private val soundManager: SoundManager,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ReactionTestViewModel(scoreRepository, soundManager) as T
        }
    }
}
