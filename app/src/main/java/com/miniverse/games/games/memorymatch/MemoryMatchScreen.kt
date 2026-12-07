package com.miniverse.games.games.memorymatch

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.QuestionMark
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.miniverse.games.core.theme.SuccessGreen
import com.miniverse.games.core.ui.GamePauseDialog
import com.miniverse.games.core.ui.GameResultDialog
import com.miniverse.games.core.ui.GameTopBar
import com.miniverse.games.core.ui.LifecyclePauseEffect
import java.util.Locale

private val MemoryAccent = Color(0xFF9B6DFF)

private data class CardSymbolStyle(
    val icon: ImageVector,
    val color: Color,
    val label: String,
)

private val cardSymbols = listOf(
    CardSymbolStyle(Icons.Rounded.Bolt, Color(0xFFF59E0B), "Bolt"),
    CardSymbolStyle(Icons.Rounded.Favorite, Color(0xFFF43F5E), "Heart"),
    CardSymbolStyle(Icons.Rounded.Diamond, Color(0xFF38BDF8), "Gem"),
    CardSymbolStyle(Icons.Rounded.Eco, Color(0xFF10B981), "Leaf"),
    CardSymbolStyle(Icons.Rounded.RocketLaunch, Color(0xFF8B5CF6), "Rocket"),
    CardSymbolStyle(Icons.Rounded.WbSunny, Color(0xFFFB923C), "Sun"),
    CardSymbolStyle(Icons.Rounded.MusicNote, Color(0xFFEC4899), "Music"),
    CardSymbolStyle(Icons.Rounded.Pets, Color(0xFF14B8A6), "Paw"),
    CardSymbolStyle(Icons.Rounded.AcUnit, Color(0xFF60A5FA), "Snowflake"),
    CardSymbolStyle(Icons.Rounded.AutoAwesome, Color(0xFFFACC15), "Sparkle"),
    CardSymbolStyle(Icons.Rounded.Extension, Color(0xFFA78BFA), "Puzzle"),
)

@Composable
fun MemoryMatchScreen(
    viewModel: MemoryMatchViewModel,
    onNavigateHome: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LifecyclePauseEffect(onPause = viewModel::pauseGame)

    val bestLabelText = if (state.bestMoves == 0) "--" else state.bestMoves.toString()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            GameTopBar(
                title = "Memory Match",
                accentColor = MemoryAccent,
                scoreLabel = "Moves",
                scoreValue = state.moves.toString(),
                bestLabel = "Best (${state.difficulty.label})",
                bestValue = bestLabelText,
                onBack = onNavigateHome,
                onPause = viewModel::pauseGame,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MemoryDifficulty.entries.forEach { diff ->
                            FilterChip(
                                selected = state.difficulty == diff,
                                onClick = { viewModel.selectDifficulty(diff) },
                                label = { Text(diff.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MemoryAccent.copy(alpha = 0.22f),
                                    selectedLabelColor = MemoryAccent,
                                ),
                                modifier = Modifier.testTag("memory_diff_${diff.key}"),
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp,
                    ) {
                        Text(
                            text = formatDuration(state.elapsedSeconds),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }
                }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(state.difficulty.columns),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    itemsIndexed(
                        items = state.cards,
                        key = { _, card -> "${state.difficulty.key}_${card.id}" },
                    ) { index, card ->
                        MemoryCardItem(
                            card = card,
                            onClick = { viewModel.onCardClick(index) },
                            modifier = Modifier.testTag("memory_card_$index"),
                        )
                    }
                }
            }
        }
    }

    if (state.isPaused) {
        GamePauseDialog(
            gameTitle = "Memory Match",
            accentColor = MemoryAccent,
            onResume = viewModel::resumeGame,
            onRestart = viewModel::restart,
            onHome = onNavigateHome,
        )
    }

    if (state.isWon && !state.isPaused) {
        GameResultDialog(
            title = "All Pairs Matched!",
            subtitle = "Completed ${state.difficulty.label} in ${formatDuration(state.elapsedSeconds)}.",
            scoreLabel = "Moves",
            scoreValue = state.moves.toString(),
            bestLabel = "Best Moves",
            bestValue = if (state.bestMoves == 0) state.moves.toString() else state.bestMoves.toString(),
            isNewBest = state.isNewBest,
            accentColor = MemoryAccent,
            onPrimaryAction = viewModel::restart,
            onHome = onNavigateHome,
        )
    }
}

@Composable
private fun MemoryCardItem(
    card: MemoryCard,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val rotation by animateFloatAsState(
        targetValue = if (card.isFaceUp || card.isMatched) 180f else 0f,
        animationSpec = tween(durationMillis = 360),
        label = "cardFlip",
    )
    val matchScale by animateFloatAsState(
        targetValue = if (card.isMatched) 1.04f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "matchPop",
    )
    val density = LocalDensity.current.density
    val symbol = cardSymbols[card.symbolId % cardSymbols.size]
    val showFront = rotation >= 90f

    Box(
        modifier = modifier
            .aspectRatio(0.82f)
            .scale(matchScale)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            }
            .clip(RoundedCornerShape(18.dp))
            .clickable(enabled = !card.isFaceUp && !card.isMatched, onClick = onClick)
            .semantics {
                contentDescription = if (showFront) symbol.label else "Hidden card"
            },
    ) {
        if (!showFront) {
            // Card back
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            listOf(
                                MemoryAccent.copy(alpha = 0.85f),
                                Color(0xFF4F46E5),
                            )
                        )
                    )
                    .border(
                        width = 1.5.dp,
                        color = Color.White.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(18.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.QuestionMark,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(28.dp),
                )
            }
        } else {
            // Card face (flipped back 180 deg horizontally so icon isn't mirrored)
            val borderColor = if (card.isMatched) SuccessGreen else symbol.color.copy(alpha = 0.55f)
            val bgColor = if (card.isMatched) {
                SuccessGreen.copy(alpha = 0.14f)
            } else {
                MaterialTheme.colorScheme.surface
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationY = 180f }
                    .background(bgColor)
                    .border(
                        width = if (card.isMatched) 2.5.dp else 1.5.dp,
                        color = borderColor,
                        shape = RoundedCornerShape(18.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = symbol.icon,
                    contentDescription = symbol.label,
                    tint = symbol.color,
                    modifier = Modifier.size(36.dp),
                )
            }
        }
    }
}

private fun formatDuration(totalSeconds: Int): String {
    val mins = totalSeconds / 60
    val secs = totalSeconds % 60
    return String.format(Locale.US, "%02d:%02d", mins, secs)
}
