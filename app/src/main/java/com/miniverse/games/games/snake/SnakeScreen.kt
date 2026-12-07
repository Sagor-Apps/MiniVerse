package com.miniverse.games.games.snake

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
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
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.miniverse.games.core.ui.GamePauseDialog
import com.miniverse.games.core.ui.GameResultDialog
import com.miniverse.games.core.ui.GameTopBar
import com.miniverse.games.core.ui.LifecyclePauseEffect
import kotlin.math.abs

private val SnakeAccent = Color(0xFF10B981)
private val SnakeTailColor = Color(0xFF0D9488)
private val SnakeHeadColor = Color(0xFF34D399)
private val FoodColor = Color(0xFFFF5E7E)

@Composable
fun SnakeScreen(
    viewModel: SnakeViewModel,
    onNavigateHome: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LifecyclePauseEffect(onPause = viewModel::pauseGame)

    LaunchedEffect(state.isPaused, state.isGameOver) {
        if (state.isPaused || state.isGameOver) return@LaunchedEffect
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dt = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    viewModel.onFrame(dt)
                }
                lastNanos = frameNanos
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            GameTopBar(
                title = "Snake",
                accentColor = SnakeAccent,
                scoreLabel = "Score",
                scoreValue = state.score.toString(),
                bestLabel = "Best",
                bestValue = state.bestScore.toString(),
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
                    .widthIn(max = 520.dp)
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (state.wrapWalls) "Walls: Wrap-Around" else "Walls: Solid",
                        style = MaterialTheme.typography.labelLarge,
                        color = SnakeAccent,
                    )
                    Text(
                        text = "Swipe anywhere to steer",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                SnakeBoardCanvas(
                    state = state,
                    onDirection = viewModel::onDirectionInput,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .aspectRatio(1f),
                )

                if (state.showDpad) {
                    SnakeDpad(onDirection = viewModel::onDirectionInput)
                }
            }
        }
    }

    if (state.isPaused) {
        GamePauseDialog(
            gameTitle = "Snake",
            accentColor = SnakeAccent,
            onResume = viewModel::resumeGame,
            onRestart = viewModel::restart,
            onHome = onNavigateHome,
        )
    }

    if (state.isGameOver && !state.isPaused) {
        GameResultDialog(
            title = "Game Over",
            subtitle = "Your serpent reached length ${state.snake.size}.",
            scoreLabel = "Score",
            scoreValue = state.score.toString(),
            bestLabel = "Best",
            bestValue = state.bestScore.toString(),
            isNewBest = state.isNewBest,
            accentColor = SnakeAccent,
            onPrimaryAction = viewModel::restart,
            onHome = onNavigateHome,
        )
    }
}

@Composable
private fun SnakeBoardCanvas(
    state: SnakeUiState,
    onDirection: (SnakeDirection) -> Unit,
    modifier: Modifier = Modifier,
) {
    var dragX by remember { mutableFloatStateOf(0f) }
    var dragY by remember { mutableFloatStateOf(0f) }

    val gridLineColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.20f)
    val boardBg = MaterialTheme.colorScheme.surface

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = boardBg,
        tonalElevation = 4.dp,
        modifier = modifier
            .border(
                width = 1.5.dp,
                color = SnakeAccent.copy(alpha = 0.30f),
                shape = RoundedCornerShape(24.dp),
            )
            .clip(RoundedCornerShape(24.dp))
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = {
                        dragX = 0f
                        dragY = 0f
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        dragX += dragAmount.x
                        dragY += dragAmount.y
                        val threshold = 32f
                        if (abs(dragX) > threshold || abs(dragY) > threshold) {
                            val dir = if (abs(dragX) > abs(dragY)) {
                                if (dragX > 0f) SnakeDirection.RIGHT else SnakeDirection.LEFT
                            } else {
                                if (dragY > 0f) SnakeDirection.DOWN else SnakeDirection.UP
                            }
                            onDirection(dir)
                            dragX = 0f
                            dragY = 0f
                        }
                    },
                )
            }
            .testTag("snake_board"),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val grid = state.gridSize
            val cellSize = size.minDimension / grid.toFloat()
            val boardOffsetX = (size.width - cellSize * grid) / 2f
            val boardOffsetY = (size.height - cellSize * grid) / 2f

            // Subtle grid lines
            for (i in 1 until grid) {
                val p = i * cellSize
                drawLine(
                    color = gridLineColor,
                    start = Offset(boardOffsetX + p, boardOffsetY),
                    end = Offset(boardOffsetX + p, boardOffsetY + cellSize * grid),
                    strokeWidth = 1f,
                )
                drawLine(
                    color = gridLineColor,
                    start = Offset(boardOffsetX, boardOffsetY + p),
                    end = Offset(boardOffsetX + cellSize * grid, boardOffsetY + p),
                    strokeWidth = 1f,
                )
            }

            // Food orb with soft outer glow
            val foodCenter = Offset(
                x = boardOffsetX + (state.food.x + 0.5f) * cellSize,
                y = boardOffsetY + (state.food.y + 0.5f) * cellSize,
            )
            drawCircle(
                color = FoodColor.copy(alpha = 0.25f),
                radius = cellSize * 0.48f,
                center = foodCenter,
            )
            drawCircle(
                color = FoodColor,
                radius = cellSize * 0.34f,
                center = foodCenter,
            )

            // Snake segments from tail to head with gradient and smooth sub-tick interpolation
            val snake = state.snake
            val prev = state.previousSnake
            val t = state.tickProgress
            val count = snake.size

            for (i in count - 1 downTo 0) {
                val currPt = snake[i]
                val prevPt = prev.getOrNull(i) ?: currPt
                val dx = currPt.x - prevPt.x
                val dy = currPt.y - prevPt.y
                val isWrapJump = abs(dx) > 1 || abs(dy) > 1

                val interpX = if (isWrapJump) currPt.x.toFloat() else prevPt.x + dx * t
                val interpY = if (isWrapJump) currPt.y.toFloat() else prevPt.y + dy * t

                val ratio = if (count <= 1) 1f else 1f - (i.toFloat() / (count - 1).toFloat())
                val segColor = lerp(SnakeTailColor, SnakeHeadColor, ratio)

                val pad = cellSize * if (i == 0) 0.06f else 0.10f
                val corner = cellSize * if (i == 0) 0.36f else 0.30f

                drawRoundRect(
                    color = segColor,
                    topLeft = Offset(
                        x = boardOffsetX + interpX * cellSize + pad,
                        y = boardOffsetY + interpY * cellSize + pad,
                    ),
                    size = Size(cellSize - pad * 2f, cellSize - pad * 2f),
                    cornerRadius = CornerRadius(corner, corner),
                )

                // Eyes on the head
                if (i == 0) {
                    val cx = boardOffsetX + (interpX + 0.5f) * cellSize
                    val cy = boardOffsetY + (interpY + 0.5f) * cellSize
                    val eyeOffsetForward = cellSize * 0.16f
                    val eyeOffsetSide = cellSize * 0.18f
                    val eyeRadius = cellSize * 0.08f

                    val (eye1, eye2) = when (state.direction) {
                        SnakeDirection.RIGHT -> Offset(cx + eyeOffsetForward, cy - eyeOffsetSide) to Offset(cx + eyeOffsetForward, cy + eyeOffsetSide)
                        SnakeDirection.LEFT -> Offset(cx - eyeOffsetForward, cy - eyeOffsetSide) to Offset(cx - eyeOffsetForward, cy + eyeOffsetSide)
                        SnakeDirection.UP -> Offset(cx - eyeOffsetSide, cy - eyeOffsetForward) to Offset(cx + eyeOffsetSide, cy - eyeOffsetForward)
                        SnakeDirection.DOWN -> Offset(cx - eyeOffsetSide, cy + eyeOffsetForward) to Offset(cx + eyeOffsetSide, cy + eyeOffsetForward)
                    }

                    drawCircle(Color.White, radius = eyeRadius * 1.3f, center = eye1)
                    drawCircle(Color.White, radius = eyeRadius * 1.3f, center = eye2)
                    drawCircle(Color(0xFF0A1914), radius = eyeRadius * 0.72f, center = eye1)
                    drawCircle(Color(0xFF0A1914), radius = eyeRadius * 0.72f, center = eye2)
                }
            }
        }
    }
}

@Composable
private fun SnakeDpad(onDirection: (SnakeDirection) -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        DpadButton(
            icon = Icons.Rounded.KeyboardArrowUp,
            contentDescription = "Move Up",
            onClick = { onDirection(SnakeDirection.UP) },
            tag = "dpad_up",
        )
        Row(horizontalArrangement = Arrangement.spacedBy(28.dp)) {
            DpadButton(
                icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                contentDescription = "Move Left",
                onClick = { onDirection(SnakeDirection.LEFT) },
                tag = "dpad_left",
            )
            Spacer(modifier = Modifier.size(4.dp))
            DpadButton(
                icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = "Move Right",
                onClick = { onDirection(SnakeDirection.RIGHT) },
                tag = "dpad_right",
            )
        }
        DpadButton(
            icon = Icons.Rounded.KeyboardArrowDown,
            contentDescription = "Move Down",
            onClick = { onDirection(SnakeDirection.DOWN) },
            tag = "dpad_down",
        )
    }
}

@Composable
private fun DpadButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    tag: String,
) {
    FilledTonalIconButton(
        onClick = onClick,
        modifier = Modifier
            .size(54.dp)
            .clip(CircleShape)
            .testTag(tag),
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = SnakeAccent.copy(alpha = 0.20f),
            contentColor = SnakeAccent,
        ),
    ) {
        Icon(icon, contentDescription = contentDescription, modifier = Modifier.size(30.dp))
    }
}
