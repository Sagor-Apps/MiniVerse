package com.miniverse.games.games.connectfour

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

class ConnectFourViewModel(
    private val scoreRepository: ScoreRepository,
    private val soundManager: SoundManager,
) : ViewModel() {

    private var cpuJob: Job? = null
    private var moveCounter = 0
    private var roundStartMs = System.currentTimeMillis()

    private val _uiState = MutableStateFlow(ConnectFourUiState())
    val uiState: StateFlow<ConnectFourUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            scoreRepository.getBestScore(MiniGameIds.CONNECT_FOUR).collect { best ->
                _uiState.update { it.copy(bestWinScore = best) }
            }
        }
    }

    fun selectMode(mode: ConnectFourMode) {
        if (_uiState.value.mode == mode) return
        cpuJob?.cancel()
        roundStartMs = System.currentTimeMillis()
        _uiState.update {
            ConnectFourUiState(
                mode = mode,
                difficulty = it.difficulty,
                bestWinScore = it.bestWinScore,
            )
        }
        soundManager.play(SoundEffect.TAP)
    }

    fun selectDifficulty(difficulty: ConnectFourDifficulty) {
        if (_uiState.value.difficulty == difficulty) return
        cpuJob?.cancel()
        roundStartMs = System.currentTimeMillis()
        _uiState.update {
            it.copy(
                board = List(ConnectFourLogic.ROWS * ConnectFourLogic.COLS) { null },
                currentTurn = DiscColor.RED,
                difficulty = difficulty,
                isCpuThinking = false,
                winningCells = emptySet(),
                outcome = null,
                lastDrop = null,
                isNewBest = false,
                isPaused = false,
            )
        }
        soundManager.play(SoundEffect.TAP)
    }

    fun onColumnClick(col: Int) {
        val state = _uiState.value
        if (state.isPaused || state.outcome != null || state.isCpuThinking) return
        if (state.mode == ConnectFourMode.VS_CPU && state.currentTurn == DiscColor.YELLOW) return

        val placed = dropDisc(col, state.currentTurn)
        if (!placed) return

        val updated = _uiState.value
        if (updated.outcome == null && updated.mode == ConnectFourMode.VS_CPU && updated.currentTurn == DiscColor.YELLOW) {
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
            val chosenCol = ConnectFourLogic.chooseCpuColumn(
                board = current.board,
                aiDisc = DiscColor.YELLOW,
                difficulty = current.difficulty,
            )
            _uiState.update { it.copy(isCpuThinking = false) }
            if (chosenCol != null) {
                dropDisc(chosenCol, DiscColor.YELLOW)
            }
        }
    }

    private fun dropDisc(col: Int, disc: DiscColor): Boolean {
        val current = _uiState.value
        val row = ConnectFourLogic.findDropRow(current.board, col) ?: return false

        val nextBoard = current.board.toMutableList().apply {
            this[ConnectFourLogic.indexOf(row, col)] = disc
        }
        val win = ConnectFourLogic.checkWinner(nextBoard)
        val isDraw = win == null && ConnectFourLogic.isBoardFull(nextBoard)
        val drop = LastMoveDrop(row = row, col = col, moveId = ++moveCounter)

        soundManager.play(SoundEffect.BOUNCE)
        soundManager.haptic(HapticType.LIGHT)

        if (win != null) {
            val outcome = if (win.winner == DiscColor.RED) {
                ConnectFourOutcome.RED_WINS
            } else {
                ConnectFourOutcome.YELLOW_WINS
            }
            val newP1Wins = if (win.winner == DiscColor.RED) current.player1Wins + 1 else current.player1Wins
            val newP2Wins = if (win.winner == DiscColor.YELLOW) current.player2OrCpuWins + 1 else current.player2OrCpuWins

            _uiState.update {
                it.copy(
                    board = nextBoard,
                    winningCells = win.cells,
                    outcome = outcome,
                    lastDrop = drop,
                    player1Wins = newP1Wins,
                    player2OrCpuWins = newP2Wins,
                )
            }
            if (win.winner == DiscColor.RED || current.mode == ConnectFourMode.TWO_PLAYERS) {
                soundManager.play(SoundEffect.WIN)
                soundManager.haptic(HapticType.SUCCESS)
            } else {
                soundManager.play(SoundEffect.GAME_OVER)
                soundManager.haptic(HapticType.ERROR)
            }
            recordRound(newP1Wins)
        } else if (isDraw) {
            _uiState.update {
                it.copy(
                    board = nextBoard,
                    outcome = ConnectFourOutcome.DRAW,
                    lastDrop = drop,
                    draws = current.draws + 1,
                )
            }
            soundManager.play(SoundEffect.TAP)
            soundManager.haptic(HapticType.MEDIUM)
            recordRound(current.player1Wins)
        } else {
            _uiState.update {
                it.copy(
                    board = nextBoard,
                    currentTurn = disc.opponent(),
                    lastDrop = drop,
                )
            }
        }
        return true
    }

    private fun recordRound(p1Wins: Int) {
        val elapsed = (System.currentTimeMillis() - roundStartMs).coerceAtLeast(1000L)
        roundStartMs = System.currentTimeMillis()
        viewModelScope.launch {
            val isNew = scoreRepository.recordGameResult(
                gameId = MiniGameIds.CONNECT_FOUR,
                score = p1Wins,
                durationMillis = elapsed,
                lowerIsBetter = false,
                updateBestScore = p1Wins > 0,
            )
            if (isNew) _uiState.update { it.copy(isNewBest = true) }
        }
    }

    fun playNextRound() {
        cpuJob?.cancel()
        roundStartMs = System.currentTimeMillis()
        _uiState.update {
            it.copy(
                board = List(ConnectFourLogic.ROWS * ConnectFourLogic.COLS) { null },
                currentTurn = DiscColor.RED,
                isCpuThinking = false,
                winningCells = emptySet(),
                outcome = null,
                lastDrop = null,
                isNewBest = false,
                isPaused = false,
            )
        }
    }

    fun restartSession() {
        cpuJob?.cancel()
        roundStartMs = System.currentTimeMillis()
        _uiState.update {
            ConnectFourUiState(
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
        if (state.outcome == null && state.mode == ConnectFourMode.VS_CPU && state.currentTurn == DiscColor.YELLOW) {
            triggerCpuTurn()
        }
    }

    class Factory(
        private val scoreRepository: ScoreRepository,
        private val soundManager: SoundManager,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ConnectFourViewModel(scoreRepository, soundManager) as T
        }
    }
}
