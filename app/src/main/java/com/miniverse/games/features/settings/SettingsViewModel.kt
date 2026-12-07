package com.miniverse.games.features.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.miniverse.games.core.audio.SoundEffect
import com.miniverse.games.core.audio.SoundManager
import com.miniverse.games.core.data.ScoreRepository
import com.miniverse.games.core.model.AppSettings
import com.miniverse.games.core.model.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val scoreRepository: ScoreRepository,
    private val soundManager: SoundManager,
) : ViewModel() {

    val settings: StateFlow<AppSettings> = scoreRepository.observeSettings()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = AppSettings(),
        )

    private val _showResetConfirmation = MutableStateFlow(false)
    val showResetConfirmation: StateFlow<Boolean> = _showResetConfirmation.asStateFlow()

    private val _scoresResetNotice = MutableStateFlow(false)
    val scoresResetNotice: StateFlow<Boolean> = _scoresResetNotice.asStateFlow()

    fun setSoundEnabled(enabled: Boolean) {
        soundManager.soundEnabled = enabled
        viewModelScope.launch {
            scoreRepository.setSoundEnabled(enabled)
            if (enabled) soundManager.play(SoundEffect.TAP)
        }
    }

    fun setVibrationEnabled(enabled: Boolean) {
        soundManager.vibrationEnabled = enabled
        viewModelScope.launch {
            scoreRepository.setVibrationEnabled(enabled)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        soundManager.play(SoundEffect.TAP)
        viewModelScope.launch {
            scoreRepository.setThemeMode(mode)
        }
    }

    fun setSnakeWrapWalls(enabled: Boolean) {
        soundManager.play(SoundEffect.TAP)
        viewModelScope.launch {
            scoreRepository.setSnakeWrapWalls(enabled)
        }
    }

    fun setSnakeShowDpad(enabled: Boolean) {
        soundManager.play(SoundEffect.TAP)
        viewModelScope.launch {
            scoreRepository.setSnakeShowDpad(enabled)
        }
    }

    fun requestResetScores() {
        _showResetConfirmation.value = true
    }

    fun dismissResetDialog() {
        _showResetConfirmation.value = false
    }

    fun confirmResetAllScores() {
        _showResetConfirmation.value = false
        viewModelScope.launch {
            scoreRepository.resetAllScores()
            _scoresResetNotice.value = true
        }
    }

    fun clearResetNotice() {
        _scoresResetNotice.value = false
    }

    class Factory(
        private val scoreRepository: ScoreRepository,
        private val soundManager: SoundManager,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SettingsViewModel(scoreRepository, soundManager) as T
        }
    }
}
