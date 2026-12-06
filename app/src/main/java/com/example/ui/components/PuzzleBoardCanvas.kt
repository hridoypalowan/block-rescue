package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.GridPos
import com.example.model.GridTile
import com.example.model.HandPointerDemo
import com.example.ui.components.TileArtworkRenderer.drawCuteBrownPuppy
import com.example.ui.components.TileArtworkRenderer.drawPuzzleTile
import com.example.ui.theme.WoodBannerDark
import com.example.ui.theme.WoodBannerMid
import com.example.ui.theme.WoodBorderDeep
import kotlin.math.abs

@Composable
fun PuzzleBoardCanvas(
    gridSize: Int,
    tiles: List<GridTile>,
    selectedTilePos: GridPos?,
    puppyWalkPos: GridPos,
    isPuppyWalking: Boolean,
    isPathComplete: Boolean,
    showHandPointer: Boolean,
    handDemo: HandPointerDemo,
    onTileTapped: (GridPos) -> Unit,
    onTileSlid: (GridPos, GridPos) -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "board_anim")
    val animPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "board_phase"
    )
    val handSlideProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "hand_slide"
    )

    var dragStartCell by remember { mutableStateOf<GridPos?>(null) }
    var dragAccumulatedOffset by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .shadow(12.dp, RoundedCornerShape(26.dp))
            .clip(RoundedCornerShape(26.dp))
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(WoodBannerMid, WoodBannerDark)
                )
            )
            .border(4.dp, WoodBorderDeep, RoundedCornerShape(26.dp))
            .padding(9.dp)
            .testTag("puzzle_board_container"),
        contentAlignment = Alignment.Center
    ) {
        // Inner dark recess of the puzzle board frame
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFF284D16))
                .border(2.dp, Color(0xFFFFD584).copy(alpha = 0.6f), RoundedCornerShape(20.dp))
                .padding(4.dp)
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("puzzle_board_canvas")
                    .pointerInput(gridSize, tiles) {
                        detectTapGestures { tapOffset ->
                            val cellSize = size.width / gridSize.toFloat()
                            val col = (tapOffset.x / cellSize).toInt().coerceIn(0, gridSize - 1)
                            val row = (tapOffset.y / cellSize).toInt().coerceIn(0, gridSize - 1)
                            onTileTapped(GridPos(row, col))
                        }
                    }
                    .pointerInput(gridSize, tiles) {
                        detectDragGestures(
                            onDragStart = { startOffset ->
                                val cellSize = size.width / gridSize.toFloat()
                                val col = (startOffset.x / cellSize).toInt().coerceIn(0, gridSize - 1)
                                val row = (startOffset.y / cellSize).toInt().coerceIn(0, gridSize - 1)
                                dragStartCell = GridPos(row, col)
                                dragAccumulatedOffset = Offset.Zero
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                dragAccumulatedOffset += dragAmount
                            },
                            onDragEnd = {
                                val start = dragStartCell
                                val threshold = (size.width / gridSize.toFloat()) * 0.28f
                                if (start != null) {
                                    val dx = dragAccumulatedOffset.x
                                    val dy = dragAccumulatedOffset.y
                                    if (abs(dx) > threshold || abs(dy) > threshold) {
                                        val target = if (abs(dx) > abs(dy)) {
                                            GridPos(start.row, (start.col + if (dx > 0) 1 else -1).coerceIn(0, gridSize - 1))
                                        } else {
                                            GridPos((start.row + if (dy > 0) 1 else -1).coerceIn(0, gridSize - 1), start.col)
                                        }
                                        if (target != start) {
                                            onTileSlid(start, target)
                                        }
                                    }
                                }
                                dragStartCell = null
                                dragAccumulatedOffset = Offset.Zero
                            }
                        )
                    }
            ) {
                val cellSize = size.width / gridSize.toFloat()

                // 1. Subtle Glowing Grid Lines Behind Interlocking Blocks
                for (i in 1 until gridSize) {
                    val linePos = i * cellSize
                    drawLine(
                        color = Color(0xFF80FF72).copy(alpha = 0.28f),
                        start = Offset(linePos, 0f),
                        end = Offset(linePos, size.height),
                        strokeWidth = 2f
                    )
                    drawLine(
                        color = Color(0xFF80FF72).copy(alpha = 0.28f),
                        start = Offset(0f, linePos),
                        end = Offset(size.width, linePos),
                        strokeWidth = 2f
                    )
                }

                // 2. Render Every Interlocking Terrain Block
                tiles.forEach { tile ->
                    val topLeft = Offset(tile.col * cellSize, tile.row * cellSize)
                    drawPuzzleTile(
                        tile = tile,
                        topLeft = topLeft,
                        tileSize = cellSize,
                        animPhase = animPhase,
                        isSelected = (selectedTilePos == tile.pos)
                    )
                }

                // 3. Render Cute Animated Brown Puppy (at (0,0) or walking along the path!)
                val activePuppyCell = if (isPuppyWalking || isPathComplete) puppyWalkPos else GridPos(0, 0)
                val puppyTopLeft = Offset(
                    activePuppyCell.col * cellSize,
                    activePuppyCell.row * cellSize
                )
                drawCuteBrownPuppy(
                    tileTopLeft = puppyTopLeft,
                    tileSize = cellSize,
                    animPhase = animPhase,
                    isRescuedOrWalking = isPuppyWalking || isPathComplete
                )

                // 4. Render Semi-Transparent Glowing Hand Pointer & Dotted Sliding Trail
                if (showHandPointer && !isPathComplete) {
                    drawGlowingHandPointerAndDottedTrail(
                        fromPos = handDemo.fromPos,
                        toPos = handDemo.toPos,
                        cellSize = cellSize,
                        slideProgress = handSlideProgress
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawGlowingHandPointerAndDottedTrail(
    fromPos: GridPos,
    toPos: GridPos,
    cellSize: Float,
    slideProgress: Float
) {
    val startCenter = Offset(
        (fromPos.col + 0.5f) * cellSize,
        (fromPos.row + 0.5f) * cellSize
    )
    val endCenter = Offset(
        (toPos.col + 0.5f) * cellSize,
        (toPos.row + 0.5f) * cellSize
    )

    // Ghostly sliding preview of the block being dragged
    val clampedT = (slideProgress * 1.25f).coerceIn(0f, 1f)
    val currentCenter = Offset(
        startCenter.x + (endCenter.x - startCenter.x) * clampedT,
        startCenter.y + (endCenter.y - startCenter.y) * clampedT
    )

    val ghostSize = cellSize * 0.82f
    drawRoundRect(
        color = Color(0x6600E5FF),
        topLeft = Offset(currentCenter.x - ghostSize * 0.5f, currentCenter.y - ghostSize * 0.5f),
        size = Size(ghostSize, ghostSize),
        cornerRadius = CornerRadius(cellSize * 0.14f, cellSize * 0.14f),
        style = Stroke(width = 4f)
    )

    // Glowing Dotted Trail Lines showing the sliding movement
    drawLine(
        color = Color(0xFF00E5FF).copy(alpha = 0.5f),
        start = startCenter,
        end = endCenter,
        strokeWidth = 10f,
        cap = StrokeCap.Round,
        pathEffect = PathEffect.dashPathEffect(
            intervals = floatArrayOf(12f, 12f),
            phase = -slideProgress * 48f
        )
    )
    drawLine(
        color = Color(0xFFFFFFFF),
        start = startCenter,
        end = endCenter,
        strokeWidth = 5f,
        cap = StrokeCap.Round,
        pathEffect = PathEffect.dashPathEffect(
            intervals = floatArrayOf(12f, 12f),
            phase = -slideProgress * 48f
        )
    )

    // Target Ring at Destination Cell
    drawCircle(
        color = Color(0xFFFFEA00).copy(alpha = 0.75f),
        radius = cellSize * 0.22f,
        center = endCenter,
        style = Stroke(
            width = 3.5f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
        )
    )

    // Semi-Transparent Glowing Hand Pointer Pressing & Dragging
    val handOffset = Offset(currentCenter.x + cellSize * 0.08f, currentCenter.y + cellSize * 0.10f)
    // Outer cyan/gold touch aura
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xAA00E5FF),
                Color(0x44FFF176),
                Color.Transparent
            ),
            center = currentCenter,
            radius = cellSize * 0.42f
        ),
        radius = cellSize * 0.42f,
        center = currentCenter
    )
    // Touch ripple circle at fingertip
    drawCircle(
        color = Color.White.copy(alpha = 0.85f),
        radius = cellSize * 0.14f,
        center = currentCenter,
        style = Stroke(width = 3f)
    )

    // Cartoon Gloved Hand Silhouette (semi-transparent glowing white/gold)
    val palmR = cellSize * 0.19f
    // Index finger pointing up-left toward center
    drawLine(
        color = Color(0xEEFFFDE7),
        start = handOffset,
        end = currentCenter,
        strokeWidth = cellSize * 0.14f,
        cap = StrokeCap.Round
    )
    // Palm
    drawCircle(
        color = Color(0xDDFFFDE7),
        radius = palmR,
        center = Offset(handOffset.x + palmR * 0.35f, handOffset.y + palmR * 0.45f)
    )
    drawCircle(
        color = Color(0xFF00B8D4),
        radius = palmR,
        center = Offset(handOffset.x + palmR * 0.35f, handOffset.y + palmR * 0.45f),
        style = Stroke(width = 3f)
    )
}
