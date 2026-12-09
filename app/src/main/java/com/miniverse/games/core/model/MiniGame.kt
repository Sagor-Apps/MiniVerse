package com.miniverse.games.core.model

import androidx.compose.ui.graphics.Color
import com.miniverse.games.core.navigation.BrickBreakerRoute
import com.miniverse.games.core.navigation.ColorMatchRoute
import com.miniverse.games.core.navigation.ConnectFourRoute
import com.miniverse.games.core.navigation.Game2048Route
import com.miniverse.games.core.navigation.MathQuizRoute
import com.miniverse.games.core.navigation.MemoryMatchRoute
import com.miniverse.games.core.navigation.MinesweeperRoute
import com.miniverse.games.core.navigation.PatternPulseRoute
import com.miniverse.games.core.navigation.PopACritterRoute
import com.miniverse.games.core.navigation.ReactionTestRoute
import com.miniverse.games.core.navigation.SkyHopRoute
import com.miniverse.games.core.navigation.SnakeRoute
import com.miniverse.games.core.navigation.SudokuRoute
import com.miniverse.games.core.navigation.TicTacToeRoute
import com.miniverse.games.core.navigation.WordSearchRoute

/**
 * Unique identifiers for every mini-game in MiniVerse.
 */
object MiniGameIds {
    const val TIC_TAC_TOE = "tic_tac_toe"
    const val MEMORY_MATCH = "memory_match"
    const val GAME_2048 = "game_2048"
    const val SNAKE = "snake"
    const val BRICK_BREAKER = "brick_breaker"

    const val SKY_HOP = "sky_hop"
    const val SUDOKU = "sudoku"
    const val MINESWEEPER = "minesweeper"
    const val POP_A_CRITTER = "pop_a_critter"
    const val REACTION_TEST = "reaction_test"
    const val COLOR_MATCH = "color_match"
    const val MATH_QUIZ = "math_quiz"
    const val WORD_SEARCH = "word_search"
    const val PATTERN_PULSE = "pattern_pulse"
    const val CONNECT_FOUR = "connect_four"
}

enum class GameCategory(val label: String) {
    ALL("All"),
    ARCADE("Arcade"),
    PUZZLE("Puzzle"),
    BRAIN("Brain"),
    BOARD("Board"),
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
    SKY_HOP,
    SUDOKU,
    MINESWEEPER,
    POP_A_CRITTER,
    REACTION_TEST,
    COLOR_MATCH,
    MATH_QUIZ,
    WORD_SEARCH,
    PATTERN_PULSE,
    CONNECT_FOUR,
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
    val category: GameCategory,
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
            category = GameCategory.BOARD,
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
            category = GameCategory.BRAIN,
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
            category = GameCategory.PUZZLE,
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
            category = GameCategory.ARCADE,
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
            category = GameCategory.ARCADE,
            iconType = GameIconType.BRICK_BREAKER,
            accentColor = Color(0xFF38BDF8),
            secondaryAccentColor = Color(0xFF6366F1),
            scoreUnit = "pts",
            higherIsBetter = true,
            route = BrickBreakerRoute,
        ),
        MiniGame(
            id = MiniGameIds.SKY_HOP,
            name = "Sky Hop",
            tagline = "Endless Flyer",
            description = "Tap to soar through glowing sky gates with crisp velocity physics.",
            category = GameCategory.ARCADE,
            iconType = GameIconType.SKY_HOP,
            accentColor = Color(0xFF0EA5E9),
            secondaryAccentColor = Color(0xFF22D3EE),
            scoreUnit = "pts",
            higherIsBetter = true,
            route = SkyHopRoute,
        ),
        MiniGame(
            id = MiniGameIds.SUDOKU,
            name = "Sudoku",
            tagline = "Logic Grid",
            description = "Solve unique 9×9 puzzles with notes, conflict checks, and smart hints.",
            category = GameCategory.PUZZLE,
            iconType = GameIconType.SUDOKU,
            accentColor = Color(0xFF6366F1),
            secondaryAccentColor = Color(0xFF818CF8),
            scoreUnit = "s",
            higherIsBetter = false,
            route = SudokuRoute,
        ),
        MiniGame(
            id = MiniGameIds.MINESWEEPER,
            name = "Minesweeper",
            tagline = "Tactical Sweep",
            description = "Uncover safe tiles, flag hidden mines, and clear grids at top speed.",
            category = GameCategory.PUZZLE,
            iconType = GameIconType.MINESWEEPER,
            accentColor = Color(0xFFF97316),
            secondaryAccentColor = Color(0xFFFB7185),
            scoreUnit = "s",
            higherIsBetter = false,
            route = MinesweeperRoute,
        ),
        MiniGame(
            id = MiniGameIds.POP_A_CRITTER,
            name = "Pop-a-Critter",
            tagline = "Whack Reflex",
            description = "Tap popping critters for combos while dodging the tricky penalty critter.",
            category = GameCategory.ARCADE,
            iconType = GameIconType.POP_A_CRITTER,
            accentColor = Color(0xFF84CC16),
            secondaryAccentColor = Color(0xFF22C55E),
            scoreUnit = "pts",
            higherIsBetter = true,
            route = PopACritterRoute,
        ),
        MiniGame(
            id = MiniGameIds.REACTION_TEST,
            name = "Reaction Test",
            tagline = "Speed Check",
            description = "Measure your millisecond reflexes across 5 precision attempts.",
            category = GameCategory.BRAIN,
            iconType = GameIconType.REACTION_TEST,
            accentColor = Color(0xFF2DD4BF),
            secondaryAccentColor = Color(0xFF06B6D4),
            scoreUnit = "ms",
            higherIsBetter = false,
            route = ReactionTestRoute,
        ),
        MiniGame(
            id = MiniGameIds.COLOR_MATCH,
            name = "Color Match",
            tagline = "Stroop Challenge",
            description = "Judge if the color word matches its ink before the shrinking timer runs out.",
            category = GameCategory.BRAIN,
            iconType = GameIconType.COLOR_MATCH,
            accentColor = Color(0xFFEC4899),
            secondaryAccentColor = Color(0xFFA855F7),
            scoreUnit = "pts",
            higherIsBetter = true,
            route = ColorMatchRoute,
        ),
        MiniGame(
            id = MiniGameIds.MATH_QUIZ,
            name = "Math Quiz",
            tagline = "Speed Arithmetic",
            description = "Race through Rush or Endless modes with escalating equations and streak bonuses.",
            category = GameCategory.BRAIN,
            iconType = GameIconType.MATH_QUIZ,
            accentColor = Color(0xFFFBBF24),
            secondaryAccentColor = Color(0xFFF59E0B),
            scoreUnit = "pts",
            higherIsBetter = true,
            route = MathQuizRoute,
        ),
        MiniGame(
            id = MiniGameIds.WORD_SEARCH,
            name = "Word Search",
            tagline = "English & বাংলা",
            description = "Swipe across grids to find themed words in English or Bangla.",
            category = GameCategory.PUZZLE,
            iconType = GameIconType.WORD_SEARCH,
            accentColor = Color(0xFFA855F7),
            secondaryAccentColor = Color(0xFF14B8A6),
            scoreUnit = "s",
            higherIsBetter = false,
            route = WordSearchRoute,
        ),
        MiniGame(
            id = MiniGameIds.PATTERN_PULSE,
            name = "Pattern Pulse",
            tagline = "Audio Memory",
            description = "Watch, listen, and repeat ever-longer sequences of glowing musical pads.",
            category = GameCategory.BRAIN,
            iconType = GameIconType.PATTERN_PULSE,
            accentColor = Color(0xFFC084FC),
            secondaryAccentColor = Color(0xFFF472B6),
            scoreUnit = "rounds",
            higherIsBetter = true,
            route = PatternPulseRoute,
        ),
        MiniGame(
            id = MiniGameIds.CONNECT_FOUR,
            name = "Connect Four",
            tagline = "Tactical Board",
            description = "Drop discs in 2-Player mode or challenge a Minimax AI across 3 skill levels.",
            category = GameCategory.BOARD,
            iconType = GameIconType.CONNECT_FOUR,
            accentColor = Color(0xFFEF4444),
            secondaryAccentColor = Color(0xFF3B82F6),
            scoreUnit = "wins",
            higherIsBetter = true,
            route = ConnectFourRoute,
        ),
    )

    fun findById(id: String): MiniGame? = games.firstOrNull { it.id == id }
}
