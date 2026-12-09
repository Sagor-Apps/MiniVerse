package com.miniverse.games

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.miniverse.games.core.di.AppContainer
import com.miniverse.games.core.model.AppSettings
import com.miniverse.games.core.navigation.BrickBreakerRoute
import com.miniverse.games.core.navigation.ColorMatchRoute
import com.miniverse.games.core.navigation.ConnectFourRoute
import com.miniverse.games.core.navigation.Game2048Route
import com.miniverse.games.core.navigation.HomeRoute
import com.miniverse.games.core.navigation.MathQuizRoute
import com.miniverse.games.core.navigation.MemoryMatchRoute
import com.miniverse.games.core.navigation.MinesweeperRoute
import com.miniverse.games.core.navigation.PatternPulseRoute
import com.miniverse.games.core.navigation.PopACritterRoute
import com.miniverse.games.core.navigation.ReactionTestRoute
import com.miniverse.games.core.navigation.SettingsRoute
import com.miniverse.games.core.navigation.SkyHopRoute
import com.miniverse.games.core.navigation.SnakeRoute
import com.miniverse.games.core.navigation.StatsRoute
import com.miniverse.games.core.navigation.SudokuRoute
import com.miniverse.games.core.navigation.TicTacToeRoute
import com.miniverse.games.core.navigation.WordSearchRoute
import com.miniverse.games.core.theme.MiniVerseBrushes
import com.miniverse.games.core.theme.MiniVerseTheme
import com.miniverse.games.core.ui.MiniVerseLogoCanvas
import com.miniverse.games.features.home.HomeScreen
import com.miniverse.games.features.home.HomeViewModel
import com.miniverse.games.features.settings.SettingsScreen
import com.miniverse.games.features.settings.SettingsViewModel
import com.miniverse.games.features.stats.StatsScreen
import com.miniverse.games.features.stats.StatsViewModel
import com.miniverse.games.games.brickbreaker.BrickBreakerScreen
import com.miniverse.games.games.brickbreaker.BrickBreakerViewModel
import com.miniverse.games.games.colormatch.ColorMatchScreen
import com.miniverse.games.games.colormatch.ColorMatchViewModel
import com.miniverse.games.games.connectfour.ConnectFourScreen
import com.miniverse.games.games.connectfour.ConnectFourViewModel
import com.miniverse.games.games.game2048.Game2048Screen
import com.miniverse.games.games.game2048.Game2048ViewModel
import com.miniverse.games.games.mathquiz.MathQuizScreen
import com.miniverse.games.games.mathquiz.MathQuizViewModel
import com.miniverse.games.games.memorymatch.MemoryMatchScreen
import com.miniverse.games.games.memorymatch.MemoryMatchViewModel
import com.miniverse.games.games.minesweeper.MinesweeperScreen
import com.miniverse.games.games.minesweeper.MinesweeperViewModel
import com.miniverse.games.games.patternpulse.PatternPulseScreen
import com.miniverse.games.games.patternpulse.PatternPulseViewModel
import com.miniverse.games.games.popacritter.PopACritterScreen
import com.miniverse.games.games.popacritter.PopACritterViewModel
import com.miniverse.games.games.reactiontest.ReactionTestScreen
import com.miniverse.games.games.reactiontest.ReactionTestViewModel
import com.miniverse.games.games.skyhop.SkyHopScreen
import com.miniverse.games.games.skyhop.SkyHopViewModel
import com.miniverse.games.games.snake.SnakeScreen
import com.miniverse.games.games.snake.SnakeViewModel
import com.miniverse.games.games.sudoku.SudokuScreen
import com.miniverse.games.games.sudoku.SudokuViewModel
import com.miniverse.games.games.tictactoe.TicTacToeScreen
import com.miniverse.games.games.tictactoe.TicTacToeViewModel
import com.miniverse.games.games.wordsearch.WordSearchScreen
import com.miniverse.games.games.wordsearch.WordSearchViewModel
import kotlinx.coroutines.delay

private data class BottomNavTab(
    val route: Any,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

@Composable
fun MiniVerseApp(container: AppContainer) {
    val settings by container.scoreRepository.observeSettings()
        .collectAsStateWithLifecycle(initialValue = AppSettings())

    LaunchedEffect(settings.soundEnabled, settings.vibrationEnabled) {
        container.soundManager.soundEnabled = settings.soundEnabled
        container.soundManager.vibrationEnabled = settings.vibrationEnabled
    }

    var showSplashOverlay by rememberSaveable { mutableStateOf(true) }

    MiniVerseTheme(themeMode = settings.themeMode) {
        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination = navBackStackEntry?.destination

        val tabs = remember {
            listOf(
                BottomNavTab(
                    route = HomeRoute,
                    labelRes = R.string.nav_games,
                    selectedIcon = Icons.Rounded.SportsEsports,
                    unselectedIcon = Icons.Outlined.SportsEsports,
                ),
                BottomNavTab(
                    route = StatsRoute,
                    labelRes = R.string.nav_stats,
                    selectedIcon = Icons.Rounded.BarChart,
                    unselectedIcon = Icons.Outlined.BarChart,
                ),
                BottomNavTab(
                    route = SettingsRoute,
                    labelRes = R.string.nav_settings,
                    selectedIcon = Icons.Rounded.Settings,
                    unselectedIcon = Icons.Outlined.Settings,
                ),
            )
        }

        val showBottomBar = currentDestination?.let { dest ->
            dest.hasRoute<HomeRoute>() || dest.hasRoute<StatsRoute>() || dest.hasRoute<SettingsRoute>()
        } ?: true

        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    if (showBottomBar) {
                        NavigationBar(
                            windowInsets = WindowInsets.navigationBars,
                            containerColor = MaterialTheme.colorScheme.surface,
                        ) {
                            tabs.forEach { tab ->
                                val selected = when (tab.route) {
                                    is HomeRoute -> currentDestination?.hasRoute<HomeRoute>() == true
                                    is StatsRoute -> currentDestination?.hasRoute<StatsRoute>() == true
                                    is SettingsRoute -> currentDestination?.hasRoute<SettingsRoute>() == true
                                    else -> false
                                }
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        navController.navigate(tab.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = stringResource(tab.labelRes),
                                        )
                                    },
                                    label = { Text(stringResource(tab.labelRes)) },
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = HomeRoute,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    enterTransition = {
                        fadeIn(tween(240)) + slideInHorizontally(tween(240)) { it / 12 }
                    },
                    exitTransition = {
                        fadeOut(tween(200)) + slideOutHorizontally(tween(200)) { -it / 16 }
                    },
                    popEnterTransition = {
                        fadeIn(tween(240)) + slideInHorizontally(tween(240)) { -it / 12 }
                    },
                    popExitTransition = {
                        fadeOut(tween(200)) + slideOutHorizontally(tween(200)) { it / 16 }
                    },
                ) {
                    composable<HomeRoute> {
                        val vm: HomeViewModel = viewModel(
                            factory = HomeViewModel.Factory(container.scoreRepository)
                        )
                        HomeScreen(
                            viewModel = vm,
                            onOpenGame = { route ->
                                navController.navigate(route)
                            },
                        )
                    }

                    composable<StatsRoute> {
                        val vm: StatsViewModel = viewModel(
                            factory = StatsViewModel.Factory(container.scoreRepository)
                        )
                        StatsScreen(viewModel = vm)
                    }

                    composable<SettingsRoute> {
                        val vm: SettingsViewModel = viewModel(
                            factory = SettingsViewModel.Factory(
                                container.scoreRepository,
                                container.soundManager,
                            )
                        )
                        SettingsScreen(viewModel = vm)
                    }

                    composable<TicTacToeRoute> {
                        val vm: TicTacToeViewModel = viewModel(
                            factory = TicTacToeViewModel.Factory(
                                container.scoreRepository,
                                container.soundManager,
                            )
                        )
                        TicTacToeScreen(
                            viewModel = vm,
                            onNavigateHome = { navController.popBackStack(HomeRoute, inclusive = false) },
                        )
                    }

                    composable<MemoryMatchRoute> {
                        val vm: MemoryMatchViewModel = viewModel(
                            factory = MemoryMatchViewModel.Factory(
                                container.scoreRepository,
                                container.soundManager,
                            )
                        )
                        MemoryMatchScreen(
                            viewModel = vm,
                            onNavigateHome = { navController.popBackStack(HomeRoute, inclusive = false) },
                        )
                    }

                    composable<Game2048Route> {
                        val vm: Game2048ViewModel = viewModel(
                            factory = Game2048ViewModel.Factory(
                                container.scoreRepository,
                                container.soundManager,
                            )
                        )
                        Game2048Screen(
                            viewModel = vm,
                            onNavigateHome = { navController.popBackStack(HomeRoute, inclusive = false) },
                        )
                    }

                    composable<SnakeRoute> {
                        val vm: SnakeViewModel = viewModel(
                            factory = SnakeViewModel.Factory(
                                container.scoreRepository,
                                container.soundManager,
                            )
                        )
                        SnakeScreen(
                            viewModel = vm,
                            onNavigateHome = { navController.popBackStack(HomeRoute, inclusive = false) },
                        )
                    }

                    composable<BrickBreakerRoute> {
                        val vm: BrickBreakerViewModel = viewModel(
                            factory = BrickBreakerViewModel.Factory(
                                container.scoreRepository,
                                container.soundManager,
                            )
                        )
                        BrickBreakerScreen(
                            viewModel = vm,
                            onNavigateHome = { navController.popBackStack(HomeRoute, inclusive = false) },
                        )
                    }

                    composable<SkyHopRoute> {
                        val vm: SkyHopViewModel = viewModel(
                            factory = SkyHopViewModel.Factory(
                                container.scoreRepository,
                                container.soundManager,
                            )
                        )
                        SkyHopScreen(
                            viewModel = vm,
                            onNavigateHome = { navController.popBackStack(HomeRoute, inclusive = false) },
                        )
                    }

                    composable<SudokuRoute> {
                        val vm: SudokuViewModel = viewModel(
                            factory = SudokuViewModel.Factory(
                                container.scoreRepository,
                                container.soundManager,
                            )
                        )
                        SudokuScreen(
                            viewModel = vm,
                            onNavigateHome = { navController.popBackStack(HomeRoute, inclusive = false) },
                        )
                    }

                    composable<MinesweeperRoute> {
                        val vm: MinesweeperViewModel = viewModel(
                            factory = MinesweeperViewModel.Factory(
                                container.scoreRepository,
                                container.soundManager,
                            )
                        )
                        MinesweeperScreen(
                            viewModel = vm,
                            onNavigateHome = { navController.popBackStack(HomeRoute, inclusive = false) },
                        )
                    }

                    composable<PopACritterRoute> {
                        val vm: PopACritterViewModel = viewModel(
                            factory = PopACritterViewModel.Factory(
                                container.scoreRepository,
                                container.soundManager,
                            )
                        )
                        PopACritterScreen(
                            viewModel = vm,
                            onNavigateHome = { navController.popBackStack(HomeRoute, inclusive = false) },
                        )
                    }

                    composable<ReactionTestRoute> {
                        val vm: ReactionTestViewModel = viewModel(
                            factory = ReactionTestViewModel.Factory(
                                container.scoreRepository,
                                container.soundManager,
                            )
                        )
                        ReactionTestScreen(
                            viewModel = vm,
                            onNavigateHome = { navController.popBackStack(HomeRoute, inclusive = false) },
                        )
                    }

                    composable<ColorMatchRoute> {
                        val vm: ColorMatchViewModel = viewModel(
                            factory = ColorMatchViewModel.Factory(
                                container.scoreRepository,
                                container.soundManager,
                            )
                        )
                        ColorMatchScreen(
                            viewModel = vm,
                            onNavigateHome = { navController.popBackStack(HomeRoute, inclusive = false) },
                        )
                    }

                    composable<MathQuizRoute> {
                        val vm: MathQuizViewModel = viewModel(
                            factory = MathQuizViewModel.Factory(
                                container.scoreRepository,
                                container.soundManager,
                            )
                        )
                        MathQuizScreen(
                            viewModel = vm,
                            onNavigateHome = { navController.popBackStack(HomeRoute, inclusive = false) },
                        )
                    }

                    composable<WordSearchRoute> {
                        val vm: WordSearchViewModel = viewModel(
                            factory = WordSearchViewModel.Factory(
                                container.scoreRepository,
                                container.soundManager,
                            )
                        )
                        WordSearchScreen(
                            viewModel = vm,
                            onNavigateHome = { navController.popBackStack(HomeRoute, inclusive = false) },
                        )
                    }

                    composable<PatternPulseRoute> {
                        val vm: PatternPulseViewModel = viewModel(
                            factory = PatternPulseViewModel.Factory(
                                container.scoreRepository,
                                container.soundManager,
                            )
                        )
                        PatternPulseScreen(
                            viewModel = vm,
                            onNavigateHome = { navController.popBackStack(HomeRoute, inclusive = false) },
                        )
                    }

                    composable<ConnectFourRoute> {
                        val vm: ConnectFourViewModel = viewModel(
                            factory = ConnectFourViewModel.Factory(
                                container.scoreRepository,
                                container.soundManager,
                            )
                        )
                        ConnectFourScreen(
                            viewModel = vm,
                            onNavigateHome = { navController.popBackStack(HomeRoute, inclusive = false) },
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = showSplashOverlay,
                exit = fadeOut(tween(320)),
            ) {
                AnimatedSplashOverlay(onFinished = { showSplashOverlay = false })
            }
        }
    }
}

@Composable
private fun AnimatedSplashOverlay(onFinished: () -> Unit) {
    val logoScale = remember { Animatable(0.75f) }
    val logoAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        logoAlpha.animateTo(1f, animationSpec = tween(260))
        logoScale.animateTo(1f, animationSpec = tween(380, easing = FastOutSlowInEasing))
        delay(350L)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MiniVerseBrushes.subtleDarkBackdrop),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .scale(logoScale.value)
                .alpha(logoAlpha.value),
        ) {
            MiniVerseLogoCanvas(modifier = Modifier.size(112.dp))
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onPrimary,
            )
            Text(
                text = stringResource(R.string.home_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
