package com.miniverse.games.core.model

import androidx.compose.ui.graphics.Color
import com.miniverse.games.core.navigation.BrickBreakerRoute
import com.miniverse.games.core.navigation.Game2048Route
import com.miniverse.games.core.navigation.MemoryMatchRoute
import com.miniverse.games.core.navigation.SnakeRoute
import com.miniverse.games.core.navigation.TicTacToeRoute

/**
 * Unique identifiers for every mini-game in MiniVerse.
 */
object MiniGameIds {
    const val TIC_TAC_TOE = "tic_tac_toe"
    const val MEMORY_MATCH = "memory_match"
    const val GAME_2048 = "game_2048"
    const val SNAKE = "snake"
    const val BRICK_BREAKER = "brick_breaker"
}

/**
 * Icon motif rendered with Compose Canvas on the Home and Stats cards.
 */
enum class GameIconType {
    TIC_TAC_TOE,
    MEMORY_MATCH,
    GAME_2048,
    SNAKE,
    BRICK_BREAKER,
}

/**
 * Descriptor for a mini-game registered in [GameRegistry].
 * Adding a new game only requires implementing its package and appending one [MiniGame] entry.
 */
data class MiniGame(
    val id: String,
    val name: String,
    val tagline: String,
    val description: String,
    val iconType: GameIconType,
    val accentColor: Color,
    val secondaryAccentColor: Color,
    val scoreUnit: String,
    val higherIsBetter: Boolean = true,
    val route: Any,
)

/**
 * Central registry read by HomeScreen and StatsScreen.
 */
object GameRegistry {
    val games: List<MiniGame> = listOf(
        MiniGame(
            id = MiniGameIds.TIC_TAC_TOE,
            name = "Tic Tac Toe",
            tagline = "Strategy Classic",
            description = "Outsmart an unbeatable Minimax AI or battle a friend pass-and-play.",
            iconType = GameIconType.TIC_TAC_TOE,
            accentColor = Color(0xFFFF5E7E),
            secondaryAccentColor = Color(0xFFFF9A62),
            scoreUnit = "wins",
            higherIsBetter = true,
            route = TicTacToeRoute,
        ),
        MiniGame(
            id = MiniGameIds.MEMORY_MATCH,
            name = "Memory Match",
            tagline = "Brain Teaser",
            description = "Flip cards in 3D, match hidden pairs, and beat your fewest-moves record.",
            iconType = GameIconType.MEMORY_MATCH,
            accentColor = Color(0xFF9B6DFF),
            secondaryAccentColor = Color(0xFF6366F1),
            scoreUnit = "moves",
            higherIsBetter = false,
            route = MemoryMatchRoute,
        ),
        MiniGame(
            id = MiniGameIds.GAME_2048,
            name = "2048",
            tagline = "Number Puzzle",
            description = "Slide and merge matching tiles to reach 2048—and keep pushing beyond.",
            iconType = GameIconType.GAME_2048,
            accentColor = Color(0xFFF59E0B),
            secondaryAccentColor = Color(0xFFEF4444),
            scoreUnit = "pts",
            higherIsBetter = true,
            route = Game2048Route,
        ),
        MiniGame(
            id = MiniGameIds.SNAKE,
            name = "Snake",
            tagline = "Retro Reflex",
            description = "Guide the neon serpent, collect energy orbs, and dodge walls or wrap around.",
            iconType = GameIconType.SNAKE,
            accentColor = Color(0xFF10B981),
            secondaryAccentColor = Color(0xFF14B8A6),
            scoreUnit = "pts",
            higherIsBetter = true,
            route = SnakeRoute,
        ),
        MiniGame(
            id = MiniGameIds.BRICK_BREAKER,
            name = "Brick Breaker",
            tagline = "Arcade Action",
            description = "Shatter 5 escalating brick formations with power-ups and precision bounces.",
            iconType = GameIconType.BRICK_BREAKER,
            accentColor = Color(0xFF38BDF8),
            secondaryAccentColor = Color(0xFF6366F1),
            scoreUnit = "pts",
            higherIsBetter = true,
            route = BrickBreakerRoute,
        ),
    )

    fun findById(id: String): MiniGame? = games.firstOrNull { it.id == id }
}
