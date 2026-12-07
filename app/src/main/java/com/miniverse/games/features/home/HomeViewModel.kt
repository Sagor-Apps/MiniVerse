package com.miniverse.games.features.home

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.miniverse.games.core.data.ScoreRepository
import com.miniverse.games.core.model.GameRegistry
import com.miniverse.games.core.model.MiniGame
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@Immutable
data class HomeGameItem(
    val game: MiniGame,
    val bestScore: Int,
    val gamesPlayed: Int,
)

@Immutable
data class HomeUiState(
    val games: List<HomeGameItem> = GameRegistry.games.map { HomeGameItem(it, 0, 0) },
    val totalGamesPlayed: Int = 0,
)

class HomeViewModel(
    scoreRepository: ScoreRepository,
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = scoreRepository.observeAllStats()
        .map { statsMap ->
            val items = GameRegistry.games.map { game ->
                val summary = statsMap[game.id]
                HomeGameItem(
                    game = game,
                    bestScore = summary?.bestScore ?: 0,
                    gamesPlayed = summary?.gamesPlayed ?: 0,
                )
            }
            HomeUiState(
                games = items,
                totalGamesPlayed = items.sumOf { it.gamesPlayed },
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = HomeUiState(),
        )

    class Factory(
        private val scoreRepository: ScoreRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HomeViewModel(scoreRepository) as T
        }
    }
}
