package com.miniverse.games.games.memorymatch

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
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MemoryMatchViewModel(
    private val scoreRepository: ScoreRepository,
    private val soundManager: SoundManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        MemoryMatchUiState(cards = MemoryMatchLogic.createDeck(MemoryDifficulty.GRID_4X4))
    )
    val uiState: StateFlow<MemoryMatchUiState> = _uiState.asStateFlow()

    private val selectedDifficulty = MutableStateFlow(MemoryDifficulty.GRID_4X4)
    private var timerJob: Job? = null
    private var mismatchJob: Job? = null
    private var hasStartedTimer = false

    init {
        viewModelScope.launch {
            selectedDifficulty.collectLatest { diff ->
                scoreRepository.getBestScore(difficultyScoreKey(diff)).collect { best ->
                    _uiState.update { it.copy(bestMoves = best) }
                }
            }
        }
    }

    fun selectDifficulty(difficulty: MemoryDifficulty) {
        if (_uiState.value.difficulty == difficulty) return
        selectedDifficulty.value = difficulty
        resetBoard(difficulty)
        soundManager.play(SoundEffect.TAP)
    }

    fun restart() {
        resetBoard(_uiState.value.difficulty)
    }

    private fun resetBoard(difficulty: MemoryDifficulty) {
        timerJob?.cancel()
        mismatchJob?.cancel()
        hasStartedTimer = false
        _uiState.update {
            MemoryMatchUiState(
                difficulty = difficulty,
                cards = MemoryMatchLogic.createDeck(difficulty),
                bestMoves = it.bestMoves,
            )
        }
    }

    fun onCardClick(index: Int) {
        val state = _uiState.value
        if (state.isPaused || state.isWon || state.isCheckingPair) return
        val card = state.cards.getOrNull(index) ?: return
        if (card.isFaceUp || card.isMatched) return

        if (!hasStartedTimer) {
            hasStartedTimer = true
            startTimer()
        }

        val flippedCards = state.cards.toMutableList()
        flippedCards[index] = card.copy(isFaceUp = true)
        val selected = state.selectedIndices + index

        soundManager.play(SoundEffect.FLIP)
        soundManager.haptic(HapticType.LIGHT)

        if (selected.size < 2) {
            _uiState.update {
                it.copy(cards = flippedCards, selectedIndices = selected)
            }
            return
        }

        val firstIndex = selected[0]
        val secondIndex = selected[1]
        val nextMoves = state.moves + 1
        val isMatch = MemoryMatchLogic.isPairMatch(flippedCards, firstIndex, secondIndex)

        if (isMatch) {
            flippedCards[firstIndex] = flippedCards[firstIndex].copy(isMatched = true)
            flippedCards[secondIndex] = flippedCards[secondIndex].copy(isMatched = true)
            val won = MemoryMatchLogic.allMatched(flippedCards)

            _uiState.update {
                it.copy(
                    cards = flippedCards,
                    selectedIndices = emptyList(),
                    moves = nextMoves,
                    matchedPairs = it.matchedPairs + 1,
                    isWon = won,
                )
            }

            if (won) {
                onGameWon(nextMoves)
            } else {
                soundManager.play(SoundEffect.MATCH)
                soundManager.haptic(HapticType.MEDIUM)
            }
        } else {
            _uiState.update {
                it.copy(
                    cards = flippedCards,
                    selectedIndices = selected,
                    isCheckingPair = true,
                    moves = nextMoves,
                )
            }
            mismatchJob?.cancel()
            mismatchJob = viewModelScope.launch {
                delay(650L)
                _uiState.update { current ->
                    val reverted = current.cards.toMutableList()
                    if (firstIndex in reverted.indices && !reverted[firstIndex].isMatched) {
                        reverted[firstIndex] = reverted[firstIndex].copy(isFaceUp = false)
                    }
                    if (secondIndex in reverted.indices && !reverted[secondIndex].isMatched) {
                        reverted[secondIndex] = reverted[secondIndex].copy(isFaceUp = false)
                    }
                    current.copy(
                        cards = reverted,
                        selectedIndices = emptyList(),
                        isCheckingPair = false,
                    )
                }
            }
        }
    }

    private fun onGameWon(moves: Int) {
        timerJob?.cancel()
        soundManager.play(SoundEffect.WIN)
        soundManager.haptic(HapticType.SUCCESS)
        val diff = _uiState.value.difficulty
        val durationMs = (_uiState.value.elapsedSeconds * 1000L).coerceAtLeast(1000L)

        viewModelScope.launch {
            val isNewDiffBest = scoreRepository.saveBestScore(
                gameId = difficultyScoreKey(diff),
                score = moves,
                lowerIsBetter = true,
            )
            scoreRepository.recordGameResult(
                gameId = MiniGameIds.MEMORY_MATCH,
                score = moves,
                durationMillis = durationMs,
                lowerIsBetter = true,
            )
            if (isNewDiffBest) {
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

    private fun difficultyScoreKey(diff: MemoryDifficulty): String =
        "${MiniGameIds.MEMORY_MATCH}_${diff.key}"

    class Factory(
        private val scoreRepository: ScoreRepository,
        private val soundManager: SoundManager,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MemoryMatchViewModel(scoreRepository, soundManager) as T
        }
    }
}
