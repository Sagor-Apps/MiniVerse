package com.miniverse.games.features.stats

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
data class PerGameStatItem(
    val game: MiniGame,
    val bestScore: Int,
    val gamesPlayed: Int,
    val totalPlayTimeMillis: Long,
)

@Immutable
data class StatsUiState(
    val perGameStats: List<PerGameStatItem> = GameRegistry.games.map {
        PerGameStatItem(it, 0, 0, 0L)
    },
    val totalGamesPlayed: Int = 0,
    val totalPlayTimeMillis: Long = 0L,
)

class StatsViewModel(
    scoreRepository: ScoreRepository,
) : ViewModel() {

    val uiState: StateFlow<StatsUiState> = scoreRepository.observeAllStats()
        .map { statsMap ->
            val items = GameRegistry.games.map { game ->
                val summary = statsMap[game.id]
                PerGameStatItem(
                    game = game,
                    bestScore = summary?.bestScore ?: 0,
                    gamesPlayed = summary?.gamesPlayed ?: 0,
                    totalPlayTimeMillis = summary?.totalPlayTimeMillis ?: 0L,
                )
            }
            StatsUiState(
                perGameStats = items,
                totalGamesPlayed = items.sumOf { it.gamesPlayed },
                totalPlayTimeMillis = items.sumOf { it.totalPlayTimeMillis },
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = StatsUiState(),
        )

    class Factory(
        private val scoreRepository: ScoreRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return StatsViewModel(scoreRepository) as T
        }
    }
}
