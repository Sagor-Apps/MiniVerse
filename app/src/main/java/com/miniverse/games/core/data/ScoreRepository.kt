package com.miniverse.games.core.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.miniverse.games.core.model.AppSettings
import com.miniverse.games.core.model.GameRegistry
import com.miniverse.games.core.model.GameStatSummary
import com.miniverse.games.core.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.miniVerseDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "miniverse_preferences"
)

/**
 * Single source of truth for offline settings, high scores, play stats, and saved game state.
 * Uses DataStore Preferences with a generic per-game key API so new games require zero schema changes.
 */
class ScoreRepository(context: Context) {

    private val dataStore = context.applicationContext.miniVerseDataStore

    private object Keys {
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val SNAKE_WRAP_WALLS = booleanPreferencesKey("snake_wrap_walls")
        val SNAKE_SHOW_DPAD = booleanPreferencesKey("snake_show_dpad")
        val GAME_2048_SAVED_STATE = stringPreferencesKey("game_2048_saved_state")
        val SUDOKU_SAVED_STATE = stringPreferencesKey("sudoku_saved_state")

        fun bestScore(gameId: String) = intPreferencesKey("best_score_$gameId")
        fun gamesPlayed(gameId: String) = intPreferencesKey("games_played_$gameId")
        fun playTimeMillis(gameId: String) = longPreferencesKey("play_time_$gameId")
    }

    fun observeSettings(): Flow<AppSettings> = dataStore.data.map { prefs ->
        val themeName = prefs[Keys.THEME_MODE]
        val theme = ThemeMode.entries.firstOrNull { it.name == themeName } ?: ThemeMode.DARK
        AppSettings(
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            vibrationEnabled = prefs[Keys.VIBRATION_ENABLED] ?: true,
            themeMode = theme,
            snakeWrapWalls = prefs[Keys.SNAKE_WRAP_WALLS] ?: false,
            snakeShowDpad = prefs[Keys.SNAKE_SHOW_DPAD] ?: false,
        )
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.VIBRATION_ENABLED] = enabled }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setSnakeWrapWalls(enabled: Boolean) {
        dataStore.edit { it[Keys.SNAKE_WRAP_WALLS] = enabled }
    }

    suspend fun setSnakeShowDpad(enabled: Boolean) {
        dataStore.edit { it[Keys.SNAKE_SHOW_DPAD] = enabled }
    }

    /**
     * Observes the best score for any game key (or difficulty-scoped key such as "memory_match_4x4").
     */
    fun getBestScore(gameId: String): Flow<Int> = dataStore.data.map { prefs ->
        prefs[Keys.bestScore(gameId)] ?: 0
    }

    suspend fun getBestScoreSnapshot(gameId: String): Int {
        return getBestScore(gameId).first()
    }

    /**
     * Saves [score] if it beats the stored best score.
     * Returns true when a new personal best was achieved.
     */
    suspend fun saveBestScore(
        gameId: String,
        score: Int,
        lowerIsBetter: Boolean = false,
    ): Boolean {
        if (score <= 0) return false
        var isNewBest = false
        dataStore.edit { prefs ->
            val key = Keys.bestScore(gameId)
            val current = prefs[key] ?: 0
            val beaten = if (lowerIsBetter) {
                current == 0 || score < current
            } else {
                score > current
            }
            if (beaten) {
                prefs[key] = score
                isNewBest = true
            }
        }
        return isNewBest
    }

    /**
     * Records a completed round/session for [gameId], updating games played, total play time,
     * and best score when applicable.
     */
    suspend fun recordGameResult(
        gameId: String,
        score: Int,
        durationMillis: Long,
        lowerIsBetter: Boolean = false,
        updateBestScore: Boolean = true,
    ): Boolean {
        var isNewBest = false
        dataStore.edit { prefs ->
            val playedKey = Keys.gamesPlayed(gameId)
            prefs[playedKey] = (prefs[playedKey] ?: 0) + 1

            val timeKey = Keys.playTimeMillis(gameId)
            prefs[timeKey] = (prefs[timeKey] ?: 0L) + durationMillis.coerceAtLeast(0L)

            if (updateBestScore && score > 0) {
                val bestKey = Keys.bestScore(gameId)
                val current = prefs[bestKey] ?: 0
                val beaten = if (lowerIsBetter) {
                    current == 0 || score < current
                } else {
                    score > current
                }
                if (beaten) {
                    prefs[bestKey] = score
                    isNewBest = true
                }
            }
        }
        return isNewBest
    }

    /**
     * Adds incremental elapsed time for games whose sessions can be paused or exited early.
     */
    suspend fun addPlayTime(gameId: String, durationMillis: Long) {
        if (durationMillis <= 0L) return
        dataStore.edit { prefs ->
            val timeKey = Keys.playTimeMillis(gameId)
            prefs[timeKey] = (prefs[timeKey] ?: 0L) + durationMillis
        }
    }

    fun observeAllStats(): Flow<Map<String, GameStatSummary>> = dataStore.data.map { prefs ->
        GameRegistry.games.associate { game ->
            game.id to GameStatSummary(
                gameId = game.id,
                bestScore = prefs[Keys.bestScore(game.id)] ?: 0,
                gamesPlayed = prefs[Keys.gamesPlayed(game.id)] ?: 0,
                totalPlayTimeMillis = prefs[Keys.playTimeMillis(game.id)] ?: 0L,
            )
        }
    }

    fun observe2048State(): Flow<String?> = dataStore.data.map { prefs ->
        prefs[Keys.GAME_2048_SAVED_STATE]
    }

    suspend fun save2048State(serializedState: String?) {
        dataStore.edit { prefs ->
            if (serializedState == null) {
                prefs.remove(Keys.GAME_2048_SAVED_STATE)
            } else {
                prefs[Keys.GAME_2048_SAVED_STATE] = serializedState
            }
        }
    }

    fun observeSudokuState(): Flow<String?> = dataStore.data.map { prefs ->
        prefs[Keys.SUDOKU_SAVED_STATE]
    }

    suspend fun saveSudokuState(serializedState: String?) {
        dataStore.edit { prefs ->
            if (serializedState == null) {
                prefs.remove(Keys.SUDOKU_SAVED_STATE)
            } else {
                prefs[Keys.SUDOKU_SAVED_STATE] = serializedState
            }
        }
    }

    suspend fun resetAllScores() {
        dataStore.edit { prefs ->
            val sound = prefs[Keys.SOUND_ENABLED]
            val vibration = prefs[Keys.VIBRATION_ENABLED]
            val theme = prefs[Keys.THEME_MODE]
            val wrap = prefs[Keys.SNAKE_WRAP_WALLS]
            val dpad = prefs[Keys.SNAKE_SHOW_DPAD]
            prefs.clear()
            sound?.let { prefs[Keys.SOUND_ENABLED] = it }
            vibration?.let { prefs[Keys.VIBRATION_ENABLED] = it }
            theme?.let { prefs[Keys.THEME_MODE] = it }
            wrap?.let { prefs[Keys.SNAKE_WRAP_WALLS] = it }
            dpad?.let { prefs[Keys.SNAKE_SHOW_DPAD] = it }
        }
    }
}
