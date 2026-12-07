package com.miniverse.games.games.game2048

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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class Game2048ViewModel(
    private val scoreRepository: ScoreRepository,
    private val soundManager: SoundManager,
) : ViewModel() {

    private val json = Json { ignoreUnknownKeys = true }
    private var nextTileId = 1L
    private var previousBoard: List<Int>? = null
    private var previousScore: Int? = null
    private var sessionStartMs: Long = System.currentTimeMillis()

    private val _uiState = MutableStateFlow(Game2048UiState())
    val uiState: StateFlow<Game2048UiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            scoreRepository.getBestScore(MiniGameIds.GAME_2048).collect { best ->
                _uiState.update { it.copy(bestScore = best) }
            }
        }

        viewModelScope.launch {
            val savedJson = scoreRepository.observe2048State().first()
            val restored = savedJson?.let { raw ->
                runCatching { json.decodeFromString<Saved2048State>(raw) }.getOrNull()
            }

            if (restored != null && restored.board.size == 16 && Game2048Logic.canMove(restored.board)) {
                previousBoard = restored.previousBoard
                previousScore = restored.previousScore
                _uiState.update {
                    it.copy(
                        board = restored.board,
                        tiles = buildTiles(restored.board),
                        score = restored.score,
                        canUndo = restored.previousBoard != null,
                        hasWonBefore = restored.hasWonBefore,
                        isGameOver = false,
                    )
                }
            } else {
                startFreshGame(persist = true)
            }
        }
    }

    fun onSwipe(direction: MoveDirection) {
        val state = _uiState.value
        if (state.isPaused || state.isGameOver || state.showWinDialog || state.board.size != 16) return

        val result = Game2048Logic.move(state.board, direction)
        if (!result.changed) return

        previousBoard = state.board
        previousScore = state.score

        val nextScore = state.score + result.scoreGained
        val reached2048 = !state.hasWonBefore && Game2048Logic.has2048Tile(result.board)
        val gameOver = !Game2048Logic.canMove(result.board)

        val tiles = buildTiles(
            board = result.board,
            mergedIndices = result.mergedIndices,
            spawnedIndex = result.spawnedIndex,
        )

        if (result.scoreGained > 0) {
            soundManager.play(SoundEffect.MERGE)
            soundManager.haptic(HapticType.MEDIUM)
        } else {
            soundManager.play(SoundEffect.TAP)
            soundManager.haptic(HapticType.LIGHT)
        }

        _uiState.update {
            it.copy(
                board = result.board,
                tiles = tiles,
                score = nextScore,
                canUndo = true,
                showWinDialog = reached2048,
                hasWonBefore = state.hasWonBefore || reached2048,
                isGameOver = gameOver,
            )
        }

        if (reached2048) {
            soundManager.play(SoundEffect.WIN)
            soundManager.haptic(HapticType.SUCCESS)
        } else if (gameOver) {
            soundManager.play(SoundEffect.GAME_OVER)
            soundManager.haptic(HapticType.ERROR)
        }

        viewModelScope.launch {
            val isNewBest = scoreRepository.saveBestScore(MiniGameIds.GAME_2048, nextScore)
            if (isNewBest) {
                _uiState.update { it.copy(isNewBest = true) }
            }
            if (gameOver) {
                val elapsed = (System.currentTimeMillis() - sessionStartMs).coerceAtLeast(1000L)
                scoreRepository.recordGameResult(
                    gameId = MiniGameIds.GAME_2048,
                    score = nextScore,
                    durationMillis = elapsed,
                )
                scoreRepository.save2048State(null)
            } else {
                persistCurrentState()
            }
        }
    }

    fun undo() {
        val prevBoard = previousBoard ?: return
        val prevScore = previousScore ?: return
        previousBoard = null
        previousScore = null

        soundManager.play(SoundEffect.FLIP)
        soundManager.haptic(HapticType.LIGHT)

        _uiState.update {
            it.copy(
                board = prevBoard,
                tiles = buildTiles(prevBoard),
                score = prevScore,
                canUndo = false,
                isGameOver = false,
                showWinDialog = false,
            )
        }
        viewModelScope.launch { persistCurrentState() }
    }

    fun continueAfterWin() {
        _uiState.update { it.copy(showWinDialog = false, hasWonBefore = true) }
        viewModelScope.launch { persistCurrentState() }
    }

    fun restart() {
        startFreshGame(persist = true)
    }

    fun pauseGame() {
        val elapsed = (System.currentTimeMillis() - sessionStartMs).coerceAtLeast(0L)
        sessionStartMs = System.currentTimeMillis()
        _uiState.update { it.copy(isPaused = true) }
        viewModelScope.launch {
            scoreRepository.addPlayTime(MiniGameIds.GAME_2048, elapsed)
            if (!_uiState.value.isGameOver) {
                persistCurrentState()
            }
        }
    }

    fun resumeGame() {
        sessionStartMs = System.currentTimeMillis()
        _uiState.update { it.copy(isPaused = false) }
    }

    private fun startFreshGame(persist: Boolean) {
        val freshBoard = Game2048Logic.createInitialBoard()
        previousBoard = null
        previousScore = null
        sessionStartMs = System.currentTimeMillis()

        _uiState.update {
            Game2048UiState(
                board = freshBoard,
                tiles = buildTiles(freshBoard),
                score = 0,
                bestScore = it.bestScore,
            )
        }
        if (persist) {
            viewModelScope.launch { persistCurrentState() }
        }
    }

    private suspend fun persistCurrentState() {
        val state = _uiState.value
        if (state.board.size != 16) return
        val payload = Saved2048State(
            board = state.board,
            score = state.score,
            previousBoard = previousBoard,
            previousScore = previousScore,
            hasWonBefore = state.hasWonBefore,
        )
        scoreRepository.save2048State(json.encodeToString(payload))
    }

    private fun buildTiles(
        board: List<Int>,
        mergedIndices: Set<Int> = emptySet(),
        spawnedIndex: Int? = null,
    ): List<Tile2048> {
        val result = ArrayList<Tile2048>(16)
        for (i in board.indices) {
            val value = board[i]
            if (value > 0) {
                result.add(
                    Tile2048(
                        id = nextTileId++,
                        value = value,
                        row = i / 4,
                        col = i % 4,
                        isNew = i == spawnedIndex,
                        isMerged = i in mergedIndices,
                    )
                )
            }
        }
        return result
    }

    class Factory(
        private val scoreRepository: ScoreRepository,
        private val soundManager: SoundManager,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return Game2048ViewModel(scoreRepository, soundManager) as T
        }
    }
}
