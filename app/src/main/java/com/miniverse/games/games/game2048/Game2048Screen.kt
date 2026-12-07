package com.miniverse.games.games.game2048

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.miniverse.games.core.ui.GamePauseDialog
import com.miniverse.games.core.ui.GameResultDialog
import com.miniverse.games.core.ui.GameTopBar
import com.miniverse.games.core.ui.LifecyclePauseEffect
import kotlin.math.abs

private val Accent2048 = Color(0xFFF59E0B)

@Composable
fun Game2048Screen(
    viewModel: Game2048ViewModel,
    onNavigateHome: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LifecyclePauseEffect(onPause = viewModel::pauseGame)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            GameTopBar(
                title = "2048",
                accentColor = Accent2048,
                scoreLabel = "Score",
                scoreValue = state.score.toString(),
                bestLabel = "Best",
                bestValue = state.bestScore.toString(),
                onBack = onNavigateHome,
                onPause = viewModel::pauseGame,
                extraAction = {
                    IconButton(
                        onClick = viewModel::undo,
                        enabled = state.canUndo,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(
                                MaterialTheme.colorScheme.surfaceVariant.copy(
                                    alpha = if (state.canUndo) 0.75f else 0.3f
                                )
                            )
                            .testTag("undo_2048_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Undo,
                            contentDescription = stringResource(R.string.cd_undo),
                            tint = if (state.canUndo) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)
                            },
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Column(
                modifier = Modifier.widthIn(max = 500.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    text = "Swipe in any direction to slide & merge tiles",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Board2048(
                    tiles = state.tiles,
                    onSwipe = viewModel::onSwipe,
                )
            }
        }
    }

    if (state.isPaused) {
        GamePauseDialog(
            gameTitle = "2048",
            accentColor = Accent2048,
            onResume = viewModel::resumeGame,
            onRestart = viewModel::restart,
            onHome = onNavigateHome,
        )
    }

    if (state.showWinDialog && !state.isPaused) {
        GameResultDialog(
            title = "You Reached 2048!",
            subtitle = "Keep merging for an even bigger high score or start fresh.",
            scoreLabel = "Score",
            scoreValue = state.score.toString(),
            bestLabel = "Best",
            bestValue = state.bestScore.toString(),
            isNewBest = state.isNewBest,
            accentColor = Accent2048,
            primaryActionLabel = "Keep Playing",
            onPrimaryAction = viewModel::continueAfterWin,
            secondaryActionLabel = "New Game",
            onSecondaryAction = viewModel::restart,
            onHome = onNavigateHome,
        )
    } else if (state.isGameOver && !state.isPaused) {
        GameResultDialog(
            title = "No Moves Left",
            subtitle = "Great run! Ready to chase a new record?",
            scoreLabel = "Final Score",
            scoreValue = state.score.toString(),
            bestLabel = "Best",
            bestValue = state.bestScore.toString(),
            isNewBest = state.isNewBest,
            accentColor = Accent2048,
            onPrimaryAction = viewModel::restart,
            onHome = onNavigateHome,
        )
    }
}

@Composable
private fun Board2048(
    tiles: List<Tile2048>,
    onSwipe: (MoveDirection) -> Unit,
) {
    var dragX by remember { mutableFloatStateOf(0f) }
    var dragY by remember { mutableFloatStateOf(0f) }
    var triggered by remember { mutableFloatStateOf(0f) }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .border(
                width = 1.dp,
                color = Accent2048.copy(alpha = 0.25f),
                shape = RoundedCornerShape(24.dp),
            )
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = {
                        dragX = 0f
                        dragY = 0f
                        triggered = 0f
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        if (triggered > 0f) return@detectDragGestures
                        dragX += dragAmount.x
                        dragY += dragAmount.y
                        val threshold = 48f
                        if (abs(dragX) > threshold || abs(dragY) > threshold) {
                            val dir = if (abs(dragX) > abs(dragY)) {
                                if (dragX > 0f) MoveDirection.RIGHT else MoveDirection.LEFT
                            } else {
                                if (dragY > 0f) MoveDirection.DOWN else MoveDirection.UP
                            }
                            triggered = 1f
                            onSwipe(dir)
                        }
                    },
                )
            }
            .testTag("board_2048"),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
        ) {
            val gap = 10.dp
            val cellSize = (maxWidth - gap * 3) / 4f

            // Empty grid backdrop
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(gap),
            ) {
                for (r in 0 until 4) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(gap),
                    ) {
                        for (c in 0 until 4) {
                            Box(
                                modifier = Modifier
                                    .size(cellSize)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.45f)),
                            )
                        }
                    }
                }
            }

            // Active tiles with animated pop-in & merge scale
            tiles.forEach { tile ->
                TileView(
                    tile = tile,
                    cellSize = cellSize,
                    gap = gap,
                )
            }
        }
    }
}

@Composable
private fun TileView(
    tile: Tile2048,
    cellSize: Dp,
    gap: Dp,
) {
    val scale = remember(tile.id) { Animatable(if (tile.isNew) 0.25f else 1f) }

    LaunchedEffect(tile.id, tile.isNew, tile.isMerged) {
        when {
            tile.isNew -> {
                scale.snapTo(0.25f)
                scale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium,
                    ),
                )
            }
            tile.isMerged -> {
                scale.snapTo(1f)
                scale.animateTo(1.16f, animationSpec = tween(90))
                scale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                )
            }
            else -> scale.snapTo(1f)
        }
    }

    val (bgColor, textColor) = tileColors(tile.value)
    val fontSize = when {
        tile.value >= 1024 -> 20.sp
        tile.value >= 128 -> 24.sp
        else -> 28.sp
    }

    val xOffset = (cellSize + gap) * tile.col
    val yOffset = (cellSize + gap) * tile.row

    Box(
        modifier = Modifier
            .offset(x = xOffset, y = yOffset)
            .size(cellSize)
            .scale(scale.value)
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = tile.value.toString(),
            fontSize = fontSize,
            fontWeight = FontWeight.ExtraBold,
            color = textColor,
        )
    }
}

private fun tileColors(value: Int): Pair<Color, Color> {
    return when (value) {
        2 -> Color(0xFFEDE9FE) to Color(0xFF2E1065)
        4 -> Color(0xFFDDD6FE) to Color(0xFF2E1065)
        8 -> Color(0xFFFDBA74) to Color(0xFF431407)
        16 -> Color(0xFFFB923C) to Color.White
        32 -> Color(0xFFF97316) to Color.White
        64 -> Color(0xFFEF4444) to Color.White
        128 -> Color(0xFFFACC15) to Color(0xFF422006)
        256 -> Color(0xFFEAB308) to Color.White
        512 -> Color(0xFF14B8A6) to Color.White
        1024 -> Color(0xFF3B82F6) to Color.White
        2048 -> Color(0xFF8B5CF6) to Color.White
        else -> Color(0xFFEC4899) to Color.White
    }
}
