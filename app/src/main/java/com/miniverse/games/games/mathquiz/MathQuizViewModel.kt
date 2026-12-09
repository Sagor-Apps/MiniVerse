package com.miniverse.games.games.mathquiz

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
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MathQuizViewModel(
    private val scoreRepository: ScoreRepository,
    private val soundManager: SoundManager,
) : ViewModel() {

    private var sessionStartMs = System.currentTimeMillis()
    private val selectedMode = MutableStateFlow(MathQuizMode.RUSH_60S)

    private val _uiState = MutableStateFlow(MathQuizUiState())
    val uiState: StateFlow<MathQuizUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            selectedMode.collectLatest { mode ->
                scoreRepository.getBestScore(modeScoreKey(mode)).collect { best ->
                    _uiState.update { it.copy(bestScore = best) }
                }
            }
        }
    }

    fun selectMode(mode: MathQuizMode) {
        if (_uiState.value.mode == mode) return
        selectedMode.value = mode
        sessionStartMs = System.currentTimeMillis()
        _uiState.update {
            MathQuizUiState(
                mode = mode,
                question = MathQuizLogic.generateQuestion(0),
                bestScore = it.bestScore,
            )
        }
        soundManager.play(SoundEffect.TAP)
    }

    fun onFrame(dt: Float) {
        val state = _uiState.value
        if (state.isPaused || state.isGameOver || state.mode != MathQuizMode.RUSH_60S) return

        val nextTime = (state.timeRemainingSec - dt).coerceAtLeast(0f)
        if (nextTime <= 0f) {
            finishGame(state.score)
        } else {
            _uiState.update { it.copy(timeRemainingSec = nextTime) }
        }
    }

    fun submitOption(chosen: Int) {
        val state = _uiState.value
        if (state.isPaused || state.isGameOver) return

        if (chosen == state.question.correctAnswer) {
            val nextStreak = state.streak + 1
            val nextScore = state.score + MathQuizLogic.pointsForAnswer(nextStreak)
            soundManager.play(SoundEffect.POP)
            soundManager.haptic(HapticType.LIGHT)

            _uiState.update {
                it.copy(
                    score = nextScore,
                    streak = nextStreak,
                    question = MathQuizLogic.generateQuestion(nextStreak),
                )
            }
            viewModelScope.launch {
                val isNew = scoreRepository.saveBestScore(modeScoreKey(state.mode), nextScore)
                scoreRepository.saveBestScore(MiniGameIds.MATH_QUIZ, nextScore)
                if (isNew) _uiState.update { it.copy(isNewBest = true) }
            }
        } else {
            soundManager.play(SoundEffect.GAME_OVER)
            soundManager.haptic(HapticType.ERROR)

            if (state.mode == MathQuizMode.ENDLESS) {
                val nextLives = state.lives - 1
                if (nextLives <= 0) {
                    finishGame(state.score)
                } else {
                    _uiState.update {
                        it.copy(
                            lives = nextLives,
                            streak = 0,
                            question = MathQuizLogic.generateQuestion(0),
                        )
                    }
                }
            } else {
                // Rush mode: reset streak and move to next question
                _uiState.update {
                    it.copy(
                        streak = 0,
                        question = MathQuizLogic.generateQuestion(0),
                    )
                }
            }
        }
    }

    private fun finishGame(finalScore: Int) {
        soundManager.play(SoundEffect.WIN)
        soundManager.haptic(HapticType.SUCCESS)
        val mode = _uiState.value.mode
        val elapsed = (System.currentTimeMillis() - sessionStartMs).coerceAtLeast(1000L)

        _uiState.update {
            it.copy(
                timeRemainingSec = if (mode == MathQuizMode.RUSH_60S) 0f else it.timeRemainingSec,
                lives = if (mode == MathQuizMode.ENDLESS) 0 else it.lives,
                isGameOver = true,
            )
        }

        viewModelScope.launch {
            val isNewModeBest = scoreRepository.saveBestScore(modeScoreKey(mode), finalScore)
            scoreRepository.recordGameResult(
                gameId = MiniGameIds.MATH_QUIZ,
                score = finalScore,
                durationMillis = elapsed,
            )
            if (isNewModeBest) _uiState.update { it.copy(isNewBest = true) }
        }
    }

    fun restart() {
        sessionStartMs = System.currentTimeMillis()
        _uiState.update {
            MathQuizUiState(
                mode = it.mode,
                question = MathQuizLogic.generateQuestion(0),
                bestScore = it.bestScore,
            )
        }
    }

    fun pauseGame() {
        val elapsed = (System.currentTimeMillis() - sessionStartMs).coerceAtLeast(0L)
        sessionStartMs = System.currentTimeMillis()
        _uiState.update { it.copy(isPaused = true) }
        viewModelScope.launch {
            scoreRepository.addPlayTime(MiniGameIds.MATH_QUIZ, elapsed)
        }
    }

    fun resumeGame() {
        sessionStartMs = System.currentTimeMillis()
        _uiState.update { it.copy(isPaused = false) }
    }

    private fun modeScoreKey(mode: MathQuizMode): String = "${MiniGameIds.MATH_QUIZ}_${mode.key}"

    class Factory(
        private val scoreRepository: ScoreRepository,
        private val soundManager: SoundManager,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MathQuizViewModel(scoreRepository, soundManager) as T
        }
    }
}
