package com.miniverse.games.games.minesweeper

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

class MinesweeperViewModel(
    private val scoreRepository: ScoreRepository,
    private val soundManager: SoundManager,
) : ViewModel() {

    private val selectedDifficulty = MutableStateFlow(MinesweeperDifficulty.EASY)
    private var timerJob: Job? = null

    private val _uiState = MutableStateFlow(MinesweeperUiState())
    val uiState: StateFlow<MinesweeperUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            selectedDifficulty.collectLatest { diff ->
                scoreRepository.getBestScore(difficultyScoreKey(diff)).collect { best ->
                    _uiState.update { it.copy(bestSeconds = best) }
                }
            }
        }
    }

    fun selectDifficulty(difficulty: MinesweeperDifficulty) {
        if (_uiState.value.difficulty == difficulty) return
        selectedDifficulty.value = difficulty
        resetGrid(difficulty)
        soundManager.play(SoundEffect.TAP)
    }

    fun restart() {
        resetGrid(_uiState.value.difficulty)
    }

    private fun resetGrid(difficulty: MinesweeperDifficulty) {
        timerJob?.cancel()
        _uiState.update {
            MinesweeperUiState(
                difficulty = difficulty,
                cells = MinesweeperLogic.createEmptyGrid(difficulty.gridSize),
                bestSeconds = it.bestSeconds,
            )
        }
    }

    fun toggleFlagMode() {
        _uiState.update { it.copy(flagMode = !it.flagMode) }
        soundManager.play(SoundEffect.TAP)
    }

    fun onCellTap(index: Int) {
        val state = _uiState.value
        if (state.isPaused || state.isWon || state.isGameOver) return

        if (state.flagMode) {
            onCellLongPress(index)
            return
        }

        val currentCell = state.cells.getOrNull(index) ?: return
        if (currentCell.isFlagged || currentCell.isRevealed) return

        val workingCells = if (!state.minesPlaced) {
            startTimer()
            MinesweeperLogic.placeMinesAfterFirstTap(
                cells = state.cells,
                size = state.difficulty.gridSize,
                mineCount = state.difficulty.mineCount,
                safeIndex = index,
            )
        } else {
            state.cells
        }

        val result = MinesweeperLogic.revealCell(
            cells = workingCells,
            size = state.difficulty.gridSize,
            index = index,
        )

        _uiState.update {
            it.copy(
                cells = result.cells,
                minesPlaced = true,
                isWon = result.won,
                isGameOver = result.hitMine,
            )
        }

        when {
            result.hitMine -> {
                timerJob?.cancel()
                soundManager.play(SoundEffect.EXPLOSION)
                soundManager.haptic(HapticType.ERROR)
                recordPlaySession(score = 0, won = false)
            }
            result.won -> {
                timerJob?.cancel()
                soundManager.play(SoundEffect.WIN)
                soundManager.haptic(HapticType.SUCCESS)
                val clearTime = _uiState.value.elapsedSeconds.coerceAtLeast(1)
                recordPlaySession(score = clearTime, won = true)
            }
            else -> {
                soundManager.play(SoundEffect.TAP)
                soundManager.haptic(HapticType.LIGHT)
            }
        }
    }

    fun onCellLongPress(index: Int) {
        val state = _uiState.value
        if (state.isPaused || state.isWon || state.isGameOver) return
        val nextCells = MinesweeperLogic.toggleFlag(state.cells, index)
        if (nextCells != state.cells) {
            soundManager.play(SoundEffect.FLIP)
            soundManager.haptic(HapticType.MEDIUM)
            _uiState.update { it.copy(cells = nextCells) }
        }
    }

    private fun recordPlaySession(score: Int, won: Boolean) {
        val diff = _uiState.value.difficulty
        val durationMs = (_uiState.value.elapsedSeconds * 1000L).coerceAtLeast(1000L)
        viewModelScope.launch {
            if (won) {
                val isNewDiffBest = scoreRepository.saveBestScore(
                    gameId = difficultyScoreKey(diff),
                    score = score,
                    lowerIsBetter = true,
                )
                scoreRepository.recordGameResult(
                    gameId = MiniGameIds.MINESWEEPER,
                    score = score,
                    durationMillis = durationMs,
                    lowerIsBetter = true,
                    updateBestScore = true,
                )
                if (isNewDiffBest) {
                    _uiState.update { it.copy(isNewBest = true) }
                }
            } else {
                scoreRepository.recordGameResult(
                    gameId = MiniGameIds.MINESWEEPER,
                    score = 0,
                    durationMillis = durationMs,
                    lowerIsBetter = true,
                    updateBestScore = false,
                )
            }
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val state = _uiState.value
                if (!state.isPaused && !state.isWon && !state.isGameOver && state.minesPlaced) {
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

    private fun difficultyScoreKey(diff: MinesweeperDifficulty): String =
        "${MiniGameIds.MINESWEEPER}_${diff.key}"

    class Factory(
        private val scoreRepository: ScoreRepository,
        private val soundManager: SoundManager,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MinesweeperViewModel(scoreRepository, soundManager) as T
        }
    }
}
