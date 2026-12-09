package com.miniverse.games.games.sudoku

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.miniverse.games.core.audio.HapticType
import com.miniverse.games.core.audio.SoundEffect
import com.miniverse.games.core.audio.SoundManager
import com.miniverse.games.core.data.ScoreRepository
import com.miniverse.games.core.model.MiniGameIds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private data class SudokuSnapshot(
    val board: List<Int>,
    val notes: List<Set<Int>>,
)

class SudokuViewModel(
    private val scoreRepository: ScoreRepository,
    private val soundManager: SoundManager,
) : ViewModel() {

    private val json = Json { ignoreUnknownKeys = true }
    private val undoStack = ArrayDeque<SudokuSnapshot>()
    private val selectedDifficulty = MutableStateFlow(SudokuDifficulty.MEDIUM)
    private var timerJob: Job? = null

    private val _uiState = MutableStateFlow(SudokuUiState())
    val uiState: StateFlow<SudokuUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            selectedDifficulty.collectLatest { diff ->
                scoreRepository.getBestScore(difficultyScoreKey(diff)).collect { best ->
                    _uiState.update { it.copy(bestSeconds = best) }
                }
            }
        }

        viewModelScope.launch {
            val savedRaw = scoreRepository.observeSudokuState().first()
            val saved = savedRaw?.let { raw ->
                runCatching { json.decodeFromString<SavedSudokuState>(raw) }.getOrNull()
            }
            if (saved != null &&
                saved.puzzle.size == 81 &&
                saved.solution.size == 81 &&
                saved.board.size == 81 &&
                !SudokuLogic.isSolved(saved.board, saved.solution)
            ) {
                val diff = SudokuDifficulty.entries.firstOrNull { it.key == saved.difficultyKey }
                    ?: SudokuDifficulty.MEDIUM
                selectedDifficulty.value = diff
                _uiState.update {
                    it.copy(
                        difficulty = diff,
                        puzzle = saved.puzzle,
                        solution = saved.solution,
                        board = saved.board,
                        notes = saved.notes.map { list -> list.toSet() },
                        conflicts = SudokuLogic.findConflicts(saved.board),
                        hintsRemaining = saved.hintsRemaining,
                        elapsedSeconds = saved.elapsedSeconds,
                        isGenerating = false,
                    )
                }
                startTimer()
            } else {
                generateNewPuzzle(SudokuDifficulty.MEDIUM)
            }
        }
    }

    fun selectDifficulty(difficulty: SudokuDifficulty) {
        if (_uiState.value.difficulty == difficulty && !_uiState.value.isGenerating) return
        selectedDifficulty.value = difficulty
        soundManager.play(SoundEffect.TAP)
        generateNewPuzzle(difficulty)
    }

    fun restart() {
        generateNewPuzzle(_uiState.value.difficulty)
    }

    private fun generateNewPuzzle(difficulty: SudokuDifficulty) {
        timerJob?.cancel()
        undoStack.clear()
        _uiState.update {
            it.copy(
                difficulty = difficulty,
                isGenerating = true,
                isWon = false,
                isNewBest = false,
                isPaused = false,
                selectedIndex = null,
                canUndo = false,
                elapsedSeconds = 0,
                hintsRemaining = 3,
            )
        }
        viewModelScope.launch {
            val generated = withContext(Dispatchers.Default) {
                SudokuLogic.generatePuzzle(difficulty)
            }
            _uiState.update {
                it.copy(
                    puzzle = generated.puzzle,
                    solution = generated.solution,
                    board = generated.puzzle,
                    notes = List(81) { emptySet() },
                    conflicts = emptySet(),
                    isGenerating = false,
                )
            }
            persistPuzzle()
            startTimer()
        }
    }

    fun selectCell(index: Int) {
        val state = _uiState.value
        if (state.isPaused || state.isWon || state.isGenerating) return
        _uiState.update { it.copy(selectedIndex = index) }
        soundManager.play(SoundEffect.TAP)
    }

    fun toggleNoteMode() {
        _uiState.update { it.copy(isNoteMode = !it.isNoteMode) }
        soundManager.play(SoundEffect.TAP)
    }

    fun onDigitInput(digit: Int) {
        val state = _uiState.value
        val idx = state.selectedIndex ?: return
        if (state.isPaused || state.isWon || state.isGenerating) return
        if (state.puzzle[idx] != 0) return // Cannot edit given clue

        undoStack.addLast(SudokuSnapshot(state.board, state.notes))

        if (state.isNoteMode && digit in 1..9) {
            val nextNotes = state.notes.toMutableList()
            val currentCellNotes = nextNotes[idx].toMutableSet()
            if (digit in currentCellNotes) currentCellNotes.remove(digit) else currentCellNotes.add(digit)
            nextNotes[idx] = currentCellNotes
            val nextBoard = state.board.toMutableList().apply { this[idx] = 0 }

            soundManager.play(SoundEffect.TAP)
            soundManager.haptic(HapticType.LIGHT)

            _uiState.update {
                it.copy(
                    board = nextBoard,
                    notes = nextNotes,
                    conflicts = SudokuLogic.findConflicts(nextBoard),
                    canUndo = undoStack.isNotEmpty(),
                )
            }
            viewModelScope.launch { persistPuzzle() }
            return
        }

        val nextBoard = state.board.toMutableList().apply { this[idx] = digit }
        val nextNotes = state.notes.toMutableList().apply {
            this[idx] = emptySet()
            if (digit in 1..9) {
                clearPeerNotes(this, idx, digit)
            }
        }
        val conflicts = SudokuLogic.findConflicts(nextBoard)
        val solved = SudokuLogic.isSolved(nextBoard, state.solution)

        if (idx in conflicts) {
            soundManager.play(SoundEffect.GAME_OVER)
            soundManager.haptic(HapticType.ERROR)
        } else {
            soundManager.play(SoundEffect.POP)
            soundManager.haptic(HapticType.LIGHT)
        }

        _uiState.update {
            it.copy(
                board = nextBoard,
                notes = nextNotes,
                conflicts = conflicts,
                canUndo = undoStack.isNotEmpty(),
                isWon = solved,
            )
        }

        if (solved) {
            onPuzzleSolved()
        } else {
            viewModelScope.launch { persistPuzzle() }
        }
    }

    fun useHint() {
        val state = _uiState.value
        if (state.isPaused || state.isWon || state.isGenerating || state.hintsRemaining <= 0) return

        val targetIdx = state.selectedIndex?.takeIf { state.board[it] != state.solution[it] }
            ?: state.board.indices.firstOrNull { state.board[it] != state.solution[it] }
            ?: return

        undoStack.addLast(SudokuSnapshot(state.board, state.notes))
        val correctDigit = state.solution[targetIdx]
        val nextBoard = state.board.toMutableList().apply { this[targetIdx] = correctDigit }
        val nextNotes = state.notes.toMutableList().apply {
            this[targetIdx] = emptySet()
            clearPeerNotes(this, targetIdx, correctDigit)
        }
        val solved = SudokuLogic.isSolved(nextBoard, state.solution)

        soundManager.play(SoundEffect.POWER_UP)
        soundManager.haptic(HapticType.MEDIUM)

        _uiState.update {
            it.copy(
                board = nextBoard,
                notes = nextNotes,
                selectedIndex = targetIdx,
                conflicts = SudokuLogic.findConflicts(nextBoard),
                hintsRemaining = it.hintsRemaining - 1,
                canUndo = undoStack.isNotEmpty(),
                isWon = solved,
            )
        }

        if (solved) {
            onPuzzleSolved()
        } else {
            viewModelScope.launch { persistPuzzle() }
        }
    }

    fun undo() {
        val state = _uiState.value
        if (state.isPaused || state.isWon || undoStack.isEmpty()) return
        val prev = undoStack.removeLast()
        soundManager.play(SoundEffect.FLIP)
        soundManager.haptic(HapticType.LIGHT)
        _uiState.update {
            it.copy(
                board = prev.board,
                notes = prev.notes,
                conflicts = SudokuLogic.findConflicts(prev.board),
                canUndo = undoStack.isNotEmpty(),
            )
        }
        viewModelScope.launch { persistPuzzle() }
    }

    private fun clearPeerNotes(notes: MutableList<Set<Int>>, index: Int, digit: Int) {
        val row = index / 9
        val col = index % 9
        for (i in 0 until 9) {
            val rIdx = row * 9 + i
            if (digit in notes[rIdx]) notes[rIdx] = notes[rIdx] - digit
            val cIdx = i * 9 + col
            if (digit in notes[cIdx]) notes[cIdx] = notes[cIdx] - digit
        }
        val boxRow = (row / 3) * 3
        val boxCol = (col / 3) * 3
        for (r in boxRow until boxRow + 3) {
            for (c in boxCol until boxCol + 3) {
                val bIdx = r * 9 + c
                if (digit in notes[bIdx]) notes[bIdx] = notes[bIdx] - digit
            }
        }
    }

    private fun onPuzzleSolved() {
        timerJob?.cancel()
        soundManager.play(SoundEffect.WIN)
        soundManager.haptic(HapticType.SUCCESS)
        val timeSec = _uiState.value.elapsedSeconds.coerceAtLeast(1)
        val diff = _uiState.value.difficulty

        viewModelScope.launch {
            val isNewDiffBest = scoreRepository.saveBestScore(
                gameId = difficultyScoreKey(diff),
                score = timeSec,
                lowerIsBetter = true,
            )
            scoreRepository.recordGameResult(
                gameId = MiniGameIds.SUDOKU,
                score = timeSec,
                durationMillis = timeSec * 1000L,
                lowerIsBetter = true,
            )
            scoreRepository.saveSudokuState(null)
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
                if (!state.isPaused && !state.isWon && !state.isGenerating) {
                    _uiState.update { it.copy(elapsedSeconds = it.elapsedSeconds + 1) }
                }
            }
        }
    }

    fun pauseGame() {
        _uiState.update { it.copy(isPaused = true) }
        viewModelScope.launch { persistPuzzle() }
    }

    fun resumeGame() {
        _uiState.update { it.copy(isPaused = false) }
    }

    private suspend fun persistPuzzle() {
        val state = _uiState.value
        if (state.isGenerating || state.isWon || state.puzzle.size != 81) return
        val snapshot = SavedSudokuState(
            difficultyKey = state.difficulty.key,
            puzzle = state.puzzle,
            solution = state.solution,
            board = state.board,
            notes = state.notes.map { it.toList() },
            hintsRemaining = state.hintsRemaining,
            elapsedSeconds = state.elapsedSeconds,
        )
        scoreRepository.saveSudokuState(json.encodeToString(snapshot))
    }

    private fun difficultyScoreKey(diff: SudokuDifficulty): String =
        "${MiniGameIds.SUDOKU}_${diff.key}"

    class Factory(
        private val scoreRepository: ScoreRepository,
        private val soundManager: SoundManager,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SudokuViewModel(scoreRepository, soundManager) as T
        }
    }
}
