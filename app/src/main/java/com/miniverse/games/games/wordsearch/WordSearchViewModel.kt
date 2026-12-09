package com.miniverse.games.games.wordsearch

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
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class WordSearchViewModel(
    private val scoreRepository: ScoreRepository,
    private val soundManager: SoundManager,
) : ViewModel() {

    private val selectedLanguage = MutableStateFlow(WordLanguage.ENGLISH)
    private val selectedSize = MutableStateFlow(WordSearchSize.SIZE_8)
    private var timerJob: Job? = null

    private val _uiState = MutableStateFlow(WordSearchUiState())
    val uiState: StateFlow<WordSearchUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(selectedLanguage, selectedSize) { lang, size -> lang to size }
                .collectLatest { (lang, size) ->
                    scoreRepository.getBestScore(scoreKey(lang, size)).collect { best ->
                        _uiState.update { it.copy(bestSeconds = best) }
                    }
                }
        }
        startNewPuzzle(WordLanguage.ENGLISH, WordSearchSize.SIZE_8)
    }

    fun selectLanguage(language: WordLanguage) {
        if (_uiState.value.language == language) return
        selectedLanguage.value = language
        soundManager.play(SoundEffect.TAP)
        startNewPuzzle(language, _uiState.value.size)
    }

    fun selectSize(size: WordSearchSize) {
        if (_uiState.value.size == size) return
        selectedSize.value = size
        soundManager.play(SoundEffect.TAP)
        startNewPuzzle(_uiState.value.language, size)
    }

    fun restart() {
        val current = _uiState.value
        startNewPuzzle(current.language, current.size)
    }

    private fun startNewPuzzle(language: WordLanguage, size: WordSearchSize) {
        timerJob?.cancel()
        val puzzle = WordSearchLogic.generatePuzzle(language = language, size = size)
        _uiState.update {
            WordSearchUiState(
                language = language,
                size = size,
                themeName = puzzle.themeName,
                grid = puzzle.grid,
                words = puzzle.words,
                selectedCells = emptyList(),
                elapsedSeconds = 0,
                bestSeconds = it.bestSeconds,
                isPaused = false,
                isWon = false,
                isNewBest = false,
            )
        }
        startTimer()
    }

    fun updateSelection(cells: List<GridCell>) {
        val state = _uiState.value
        if (state.isPaused || state.isWon) return
        if (cells != state.selectedCells) {
            _uiState.update { it.copy(selectedCells = cells) }
        }
    }

    fun commitSelection() {
        val state = _uiState.value
        if (state.isPaused || state.isWon) {
            _uiState.update { it.copy(selectedCells = emptyList()) }
            return
        }

        val matchIdx = WordSearchLogic.findMatchingWordIndex(state.selectedCells, state.words)
        if (matchIdx != null) {
            val updatedWords = state.words.toMutableList()
            updatedWords[matchIdx] = updatedWords[matchIdx].copy(found = true)
            val allFound = updatedWords.all { it.found }

            _uiState.update {
                it.copy(
                    words = updatedWords,
                    selectedCells = emptyList(),
                    isWon = allFound,
                )
            }

            if (allFound) {
                timerJob?.cancel()
                soundManager.play(SoundEffect.WIN)
                soundManager.haptic(HapticType.SUCCESS)
                recordWin()
            } else {
                soundManager.play(SoundEffect.MATCH)
                soundManager.haptic(HapticType.MEDIUM)
            }
        } else {
            _uiState.update { it.copy(selectedCells = emptyList()) }
        }
    }

    private fun recordWin() {
        val state = _uiState.value
        val clearSeconds = state.elapsedSeconds.coerceAtLeast(1)
        val durationMs = clearSeconds * 1000L
        viewModelScope.launch {
            val isNewModeBest = scoreRepository.saveBestScore(
                gameId = scoreKey(state.language, state.size),
                score = clearSeconds,
                lowerIsBetter = true,
            )
            scoreRepository.recordGameResult(
                gameId = MiniGameIds.WORD_SEARCH,
                score = clearSeconds,
                durationMillis = durationMs,
                lowerIsBetter = true,
                updateBestScore = true,
            )
            if (isNewModeBest) {
                _uiState.update { it.copy(isNewBest = true) }
            }
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val state = _uiState.value
                if (!state.isPaused && !state.isWon) {
                    _uiState.update { it.copy(elapsedSeconds = it.elapsedSeconds + 1) }
                }
            }
        }
    }

    fun pauseGame() {
        _uiState.update { it.copy(isPaused = true) }
    }

    fun resumeGame() {
        _uiState.update { it.copy(isPaused = false) }
    }

    private fun scoreKey(language: WordLanguage, size: WordSearchSize): String =
        "${MiniGameIds.WORD_SEARCH}_${language.key}_${size.key}"

    class Factory(
        private val scoreRepository: ScoreRepository,
        private val soundManager: SoundManager,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return WordSearchViewModel(scoreRepository, soundManager) as T
        }
    }
}
