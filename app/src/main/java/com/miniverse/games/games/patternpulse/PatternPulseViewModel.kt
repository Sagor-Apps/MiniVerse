package com.miniverse.games.games.patternpulse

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

class PatternPulseViewModel(
    private val scoreRepository: ScoreRepository,
    private val soundManager: SoundManager,
) : ViewModel() {

    private var playbackJob: Job? = null
    private var flashClearJob: Job? = null
    private var sessionStartMs = System.currentTimeMillis()

    private val _uiState = MutableStateFlow(PatternPulseUiState())
    val uiState: StateFlow<PatternPulseUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            scoreRepository.getBestScore(MiniGameIds.PATTERN_PULSE).collect { best ->
                _uiState.update { it.copy(bestRounds = best) }
            }
        }
    }

    fun startGame() {
        playbackJob?.cancel()
        flashClearJob?.cancel()
        sessionStartMs = System.currentTimeMillis()
        val firstSeq = PatternPulseLogic.appendNextStep(emptyList())
        _uiState.update {
            PatternPulseUiState(
                sequence = firstSeq,
                round = 0,
                bestRounds = it.bestRounds,
                phase = PulsePhase.WATCHING,
            )
        }
        playSequence(firstSeq, round = 0)
    }

    fun onPadTap(padIndex: Int) {
        val state = _uiState.value
        if (state.isPaused || state.phase != PulsePhase.REPEATING) return

        flashPadFeedback(padIndex)

        val expected = state.sequence.getOrNull(state.inputIndex) ?: return
        if (padIndex != expected) {
            handleMistake()
            return
        }

        val nextInput = state.inputIndex + 1
        if (nextInput >= state.sequence.size) {
            val completedRound = state.sequence.size
            val nextSequence = PatternPulseLogic.appendNextStep(state.sequence)
            _uiState.update {
                it.copy(
                    round = completedRound,
                    inputIndex = 0,
                    sequence = nextSequence,
                    phase = PulsePhase.WATCHING,
                )
            }
            viewModelScope.launch {
                val isNew = scoreRepository.saveBestScore(MiniGameIds.PATTERN_PULSE, completedRound)
                if (isNew) _uiState.update { it.copy(isNewBest = true) }
            }
            playbackJob?.cancel()
            playbackJob = viewModelScope.launch {
                delay(550L)
                if (!_uiState.value.isPaused && _uiState.value.phase == PulsePhase.WATCHING) {
                    playSequenceInternal(nextSequence, completedRound)
                }
            }
        } else {
            _uiState.update { it.copy(inputIndex = nextInput) }
        }
    }

    private fun playSequence(sequence: List<Int>, round: Int) {
        playbackJob?.cancel()
        playbackJob = viewModelScope.launch {
            delay(360L)
            playSequenceInternal(sequence, round)
        }
    }

    private suspend fun playSequenceInternal(sequence: List<Int>, round: Int) {
        val flashMs = PatternPulseLogic.flashDurationMs(round)
        val gapMs = PatternPulseLogic.gapDurationMs(round)

        for (pad in sequence) {
            if (_uiState.value.isPaused) return
            _uiState.update { it.copy(activePad = pad) }
            playPadTone(pad)
            soundManager.haptic(HapticType.LIGHT)
            delay(flashMs)
            _uiState.update { it.copy(activePad = null) }
            delay(gapMs)
        }
        if (!_uiState.value.isPaused) {
            _uiState.update { it.copy(phase = PulsePhase.REPEATING, inputIndex = 0, activePad = null) }
        }
    }

    private fun flashPadFeedback(padIndex: Int) {
        playPadTone(padIndex)
        soundManager.haptic(HapticType.LIGHT)
        flashClearJob?.cancel()
        _uiState.update { it.copy(activePad = padIndex) }
        flashClearJob = viewModelScope.launch {
            delay(180L)
            _uiState.update { if (it.activePad == padIndex) it.copy(activePad = null) else it }
        }
    }

    private fun playPadTone(padIndex: Int) {
        val effect = when (padIndex) {
            0 -> SoundEffect.PAD_0
            1 -> SoundEffect.PAD_1
            2 -> SoundEffect.PAD_2
            else -> SoundEffect.PAD_3
        }
        soundManager.play(effect)
    }

    private fun handleMistake() {
        playbackJob?.cancel()
        soundManager.play(SoundEffect.GAME_OVER)
        soundManager.haptic(HapticType.ERROR)
        val finalRound = _uiState.value.round
        val elapsed = (System.currentTimeMillis() - sessionStartMs).coerceAtLeast(1000L)
        _uiState.update { it.copy(phase = PulsePhase.GAME_OVER, activePad = null) }
        viewModelScope.launch {
            val isNew = scoreRepository.recordGameResult(
                gameId = MiniGameIds.PATTERN_PULSE,
                score = finalRound,
                durationMillis = elapsed,
            )
            if (isNew) _uiState.update { it.copy(isNewBest = true) }
        }
    }

    fun restart() {
        startGame()
    }

    fun pauseGame() {
        playbackJob?.cancel()
        val elapsed = (System.currentTimeMillis() - sessionStartMs).coerceAtLeast(0L)
        sessionStartMs = System.currentTimeMillis()
        _uiState.update { it.copy(isPaused = true, activePad = null) }
        viewModelScope.launch {
            scoreRepository.addPlayTime(MiniGameIds.PATTERN_PULSE, elapsed)
        }
    }

    fun resumeGame() {
        sessionStartMs = System.currentTimeMillis()
        val state = _uiState.value
        _uiState.update { it.copy(isPaused = false) }
        if (state.phase == PulsePhase.WATCHING && state.sequence.isNotEmpty()) {
            playSequence(state.sequence, state.round)
        }
    }

    class Factory(
        private val scoreRepository: ScoreRepository,
        private val soundManager: SoundManager,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PatternPulseViewModel(scoreRepository, soundManager) as T
        }
    }
}
