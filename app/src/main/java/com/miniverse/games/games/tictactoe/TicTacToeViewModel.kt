package com.miniverse.games.games.tictactoe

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

class TicTacToeViewModel(
    private val scoreRepository: ScoreRepository,
    private val soundManager: SoundManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(TicTacToeUiState())
    val uiState: StateFlow<TicTacToeUiState> = _uiState.asStateFlow()

    private var cpuJob: Job? = null
    private var roundStartMs: Long = System.currentTimeMillis()

    init {
        viewModelScope.launch {
            scoreRepository.getBestScore(MiniGameIds.TIC_TAC_TOE).collect { best ->
                _uiState.update { it.copy(bestWinScore = best) }
            }
        }
    }

    fun selectMode(mode: TicTacToeMode) {
        if (_uiState.value.mode == mode) return
        cpuJob?.cancel()
        roundStartMs = System.currentTimeMillis()
        _uiState.update {
            TicTacToeUiState(
                mode = mode,
                difficulty = it.difficulty,
                bestWinScore = it.bestWinScore,
            )
        }
        soundManager.play(SoundEffect.TAP)
    }

    fun selectDifficulty(difficulty: CpuDifficulty) {
        if (_uiState.value.difficulty == difficulty) return
        cpuJob?.cancel()
        roundStartMs = System.currentTimeMillis()
        _uiState.update {
            it.copy(
                board = List(9) { null },
                currentTurn = PlayerMark.X,
                difficulty = difficulty,
                isCpuThinking = false,
                winningCells = emptyList(),
                outcome = null,
                isNewBest = false,
                isPaused = false,
            )
        }
        soundManager.play(SoundEffect.TAP)
    }

    fun onCellClick(index: Int) {
        val state = _uiState.value
        if (state.isPaused || state.outcome != null || state.isCpuThinking) return
        if (index !in 0..8 || state.board[index] != null) return

        val mark = state.currentTurn
        applyMove(index, mark)

        val updated = _uiState.value
        if (updated.outcome == null && updated.mode == TicTacToeMode.VS_CPU && updated.currentTurn == PlayerMark.O) {
            triggerCpuTurn()
        }
    }

    private fun triggerCpuTurn() {
        cpuJob?.cancel()
        _uiState.update { it.copy(isCpuThinking = true) }
        cpuJob = viewModelScope.launch {
            delay(360L)
            val current = _uiState.value
            if (current.isPaused || current.outcome != null) {
                _uiState.update { it.copy(isCpuThinking = false) }
                return@launch
            }
            val move = TicTacToeLogic.chooseCpuMove(
                board = current.board,
                aiMark = PlayerMark.O,
                difficulty = current.difficulty,
            )
            _uiState.update { it.copy(isCpuThinking = false) }
            if (move != null) {
                applyMove(move, PlayerMark.O)
            }
        }
    }

    private fun applyMove(index: Int, mark: PlayerMark) {
        val current = _uiState.value
        if (current.board[index] != null || current.outcome != null) return

        val nextBoard = current.board.toMutableList().apply { this[index] = mark }
        val win = TicTacToeLogic.checkWinner(nextBoard)
        val isDraw = win == null && TicTacToeLogic.isBoardFull(nextBoard)

        soundManager.play(SoundEffect.TAP)
        soundManager.haptic(HapticType.LIGHT)

        if (win != null) {
            val outcome = if (win.winner == PlayerMark.X) TicTacToeOutcome.X_WINS else TicTacToeOutcome.O_WINS
            val newP1Wins = if (win.winner == PlayerMark.X) current.player1Wins + 1 else current.player1Wins
            val newP2Wins = if (win.winner == PlayerMark.O) current.player2OrCpuWins + 1 else current.player2OrCpuWins

            _uiState.update {
                it.copy(
                    board = nextBoard,
                    winningCells = win.cells,
                    outcome = outcome,
                    player1Wins = newP1Wins,
                    player2OrCpuWins = newP2Wins,
                )
            }

            if (win.winner == PlayerMark.X || current.mode == TicTacToeMode.TWO_PLAYERS) {
                soundManager.play(SoundEffect.WIN)
                soundManager.haptic(HapticType.SUCCESS)
            } else {
                soundManager.play(SoundEffect.GAME_OVER)
                soundManager.haptic(HapticType.ERROR)
            }
            recordRound(scoreToSave = newP1Wins)
        } else if (isDraw) {
            _uiState.update {
                it.copy(
                    board = nextBoard,
                    outcome = TicTacToeOutcome.DRAW,
                    draws = current.draws + 1,
                )
            }
            soundManager.play(SoundEffect.BOUNCE)
            soundManager.haptic(HapticType.MEDIUM)
            recordRound(scoreToSave = current.player1Wins)
        } else {
            _uiState.update {
                it.copy(
                    board = nextBoard,
                    currentTurn = mark.opponent(),
                )
            }
        }
    }

    private fun recordRound(scoreToSave: Int) {
        val elapsed = (System.currentTimeMillis() - roundStartMs).coerceAtLeast(1000L)
        roundStartMs = System.currentTimeMillis()
        viewModelScope.launch {
            val isNewBest = scoreRepository.recordGameResult(
                gameId = MiniGameIds.TIC_TAC_TOE,
                score = scoreToSave,
                durationMillis = elapsed,
                lowerIsBetter = false,
                updateBestScore = scoreToSave > 0,
            )
            if (isNewBest) {
                _uiState.update { it.copy(isNewBest = true) }
            }
        }
    }

    fun playNextRound() {
        cpuJob?.cancel()
        roundStartMs = System.currentTimeMillis()
        _uiState.update {
            it.copy(
                board = List(9) { null },
                currentTurn = PlayerMark.X,
                isCpuThinking = false,
                winningCells = emptyList(),
                outcome = null,
                isNewBest = false,
                isPaused = false,
            )
        }
    }

    fun restartSession() {
        cpuJob?.cancel()
        roundStartMs = System.currentTimeMillis()
        _uiState.update {
            TicTacToeUiState(
                mode = it.mode,
                difficulty = it.difficulty,
                bestWinScore = it.bestWinScore,
            )
        }
    }

    fun pauseGame() {
        cpuJob?.cancel()
        _uiState.update { it.copy(isPaused = true, isCpuThinking = false) }
    }

    fun resumeGame() {
        _uiState.update { it.copy(isPaused = false) }
        val state = _uiState.value
        if (state.outcome == null && state.mode == TicTacToeMode.VS_CPU && state.currentTurn == PlayerMark.O) {
            triggerCpuTurn()
        }
    }

    class Factory(
        private val scoreRepository: ScoreRepository,
        private val soundManager: SoundManager,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TicTacToeViewModel(scoreRepository, soundManager) as T
        }
    }
}
