package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.model.Direction
import com.example.model.GridTile
import com.example.model.TileType
import kotlin.math.cos
import kotlin.math.sin

object TileArtworkRenderer {

    fun DrawScope.drawPuzzleTile(
        tile: GridTile,
        topLeft: Offset,
        tileSize: Float,
        animPhase: Float,
        isSelected: Boolean
    ) {
        val pad = tileSize * 0.045f
        val innerPos = Offset(topLeft.x + pad, topLeft.y + pad)
        val innerSize = tileSize - pad * 2f
        val corner = CornerRadius(tileSize * 0.16f, tileSize * 0.16f)

        // 1. Base Terrain Block with 3D Cartoon Bevel
        when (tile.type) {
            TileType.WATER_HAZARD -> drawWaterHazardTile(innerPos, innerSize, corner, animPhase)
            TileType.STONE_BLOCK -> drawStoneBlockTile(innerPos, innerSize, corner)
            TileType.GRASS_EMPTY -> drawEmptyGrassSlot(innerPos, innerSize, corner)
            else -> drawGrassAndPathBlock(tile, innerPos, innerSize, corner, animPhase)
        }

        // 2. Specific Foreground Obstacles or Landmarks
        when (tile.type) {
            TileType.SPIKED_BUSH -> drawSpikedBushObstacle(innerPos, innerSize, animPhase)
            TileType.LOCKED_GATE -> drawLockedGateObstacle(innerPos, innerSize)
            TileType.DOGHOUSE_GOAL -> drawRedDoghouse(innerPos, innerSize, tile.isOnWinningPath)
            else -> Unit
        }

        // 3. Glowing Grid Line & Selection / Hint Highlight
        if (tile.isHintHighlighted || isSelected) {
            val glowColor = if (tile.isHintHighlighted) Color(0xFFFFEA00) else Color(0xFF00E5FF)
            drawRoundRect(
                color = glowColor.copy(alpha = 0.45f + 0.35f * sin(animPhase * 6.28f)),
                topLeft = Offset(topLeft.x + pad * 0.4f, topLeft.y + pad * 0.4f),
                size = Size(tileSize - pad * 0.8f, tileSize - pad * 0.8f),
                cornerRadius = corner,
                style = Stroke(width = tileSize * 0.065f)
            )
        } else if (tile.isConnectedToPuppy) {
            drawRoundRect(
                color = Color(0xFF9EFF69).copy(alpha = 0.65f),
                topLeft = innerPos,
                size = Size(innerSize, innerSize),
                cornerRadius = corner,
                style = Stroke(width = tileSize * 0.035f)
            )
        }

        // 4. Highlighted "Arrow" Markers on Movable Blocks
        if (tile.slideArrows.isNotEmpty()) {
            drawSlideArrowMarkers(innerPos, innerSize, tile.slideArrows, animPhase)
        }
    }

    private fun DrawScope.drawEmptyGrassSlot(
        pos: Offset,
        size: Float,
        corner: CornerRadius
    ) {
        // Recessed grassy socket where blocks can slide
        drawRoundRect(
            color = Color(0xFF33691E),
            topLeft = pos,
            size = Size(size, size),
            cornerRadius = corner
        )
        drawRoundRect(
            color = Color(0xFF558B2F),
            topLeft = Offset(pos.x + size * 0.05f, pos.y + size * 0.05f),
            size = Size(size * 0.90f, size * 0.90f),
            cornerRadius = corner
        )
        // Subtle dashed inner guide showing a block can slide here
        drawRoundRect(
            color = Color(0xFFB9F6CA).copy(alpha = 0.55f),
            topLeft = Offset(pos.x + size * 0.12f, pos.y + size * 0.12f),
            size = Size(size * 0.76f, size * 0.76f),
            cornerRadius = CornerRadius(size * 0.10f, size * 0.10f),
            style = Stroke(
                width = 2.5f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
            )
        )
    }

    private fun DrawScope.drawGrassAndPathBlock(
        tile: GridTile,
        pos: Offset,
        size: Float,
        corner: CornerRadius,
        animPhase: Float
    ) {
        // 3D Bottom Bevel
        drawRoundRect(
            color = Color(0xFF3E8E1E),
            topLeft = Offset(pos.x, pos.y + size * 0.06f),
            size = Size(size, size * 0.94f),
            cornerRadius = corner
        )
        // Lush Grass Top Face
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF84E055), Color(0xFF5EC234)),
                startY = pos.y,
                endY = pos.y + size
            ),
            topLeft = pos,
            size = Size(size, size * 0.92f),
            cornerRadius = corner
        )
        // Cartoon Block Outline
        drawRoundRect(
            color = Color(0xFF255D10),
            topLeft = pos,
            size = Size(size, size * 0.94f),
            cornerRadius = corner,
            style = Stroke(width = 3f)
        )

        // If Wood Bridge, draw water channel underneath first
        if (tile.type == TileType.WOOD_BRIDGE) {
            drawRoundRect(
                color = Color(0xFF0288D1),
                topLeft = Offset(pos.x + size * 0.06f, pos.y + size * 0.06f),
                size = Size(size * 0.88f, size * 0.84f),
                cornerRadius = corner
            )
        }

        // Draw Dirt or Wooden Bridge Pathways for active openings
        val openings = if (tile.type == TileType.LOCKED_GATE) {
            setOf(Direction.NORTH, Direction.SOUTH)
        } else {
            tile.activeOpenings()
        }

        if (openings.isNotEmpty()) {
            val center = Offset(pos.x + size * 0.5f, pos.y + size * 0.47f)
            val pathWidth = size * 0.44f
            val borderColor = if (tile.type == TileType.WOOD_BRIDGE) Color(0xFF5D3410) else Color(0xFF8C5320)
            val fillColor = if (tile.type == TileType.WOOD_BRIDGE) Color(0xFFC87D3B) else Color(0xFFE3A869)

            // Outer Cobble / Border Layer
            drawCircle(
                color = borderColor,
                radius = pathWidth * 0.56f,
                center = center
            )
            openings.forEach { dir ->
                val endPoint = when (dir) {
                    Direction.NORTH -> Offset(center.x, pos.y)
                    Direction.SOUTH -> Offset(center.x, pos.y + size * 0.94f)
                    Direction.WEST -> Offset(pos.x, center.y)
                    Direction.EAST -> Offset(pos.x + size, center.y)
                }
                drawLine(
                    color = borderColor,
                    start = center,
                    end = endPoint,
                    strokeWidth = pathWidth * 1.12f,
                    cap = StrokeCap.Butt
                )
            }

            // Inner Warm Dirt / Bridge Plank Fill
            drawCircle(
                color = fillColor,
                radius = pathWidth * 0.44f,
                center = center
            )
            openings.forEach { dir ->
                val endPoint = when (dir) {
                    Direction.NORTH -> Offset(center.x, pos.y)
                    Direction.SOUTH -> Offset(center.x, pos.y + size * 0.94f)
                    Direction.WEST -> Offset(pos.x, center.y)
                    Direction.EAST -> Offset(pos.x + size, center.y)
                }
                drawLine(
                    color = fillColor,
                    start = center,
                    end = endPoint,
                    strokeWidth = pathWidth * 0.88f,
                    cap = StrokeCap.Butt
                )

                // If Wood Bridge, draw plank lines across the bridge
                if (tile.type == TileType.WOOD_BRIDGE) {
                    for (step in 1..3) {
                        val t = step * 0.25f
                        val px = center.x + (endPoint.x - center.x) * t
                        val py = center.y + (endPoint.y - center.y) * t
                        if (dir == Direction.EAST || dir == Direction.WEST) {
                            drawLine(
                                color = Color(0xFF6D3B0E),
                                start = Offset(px, center.y - pathWidth * 0.42f),
                                end = Offset(px, center.y + pathWidth * 0.42f),
                                strokeWidth = 3f
                            )
                        } else {
                            drawLine(
                                color = Color(0xFF6D3B0E),
                                start = Offset(center.x - pathWidth * 0.42f, py),
                                end = Offset(center.x + pathWidth * 0.42f, py),
                                strokeWidth = 3f
                            )
                        }
                    }
                }
            }

            // Connected Path Glow & Pawprint Trail
            if (tile.isConnectedToPuppy || tile.isOnWinningPath) {
                val trailGlow = if (tile.isOnWinningPath) Color(0xFFFFEA00) else Color(0xFFFFF59D)
                openings.forEach { dir ->
                    val endPoint = when (dir) {
                        Direction.NORTH -> Offset(center.x, pos.y)
                        Direction.SOUTH -> Offset(center.x, pos.y + size * 0.94f)
                        Direction.WEST -> Offset(pos.x, center.y)
                        Direction.EAST -> Offset(pos.x + size, center.y)
                    }
                    drawLine(
                        color = trailGlow.copy(alpha = 0.55f + 0.25f * sin(animPhase * 6.28f)),
                        start = center,
                        end = endPoint,
                        strokeWidth = pathWidth * 0.26f,
                        cap = StrokeCap.Round
                    )
                }
                // Cute mini pawprint in center of connected tile
                drawCircle(
                    color = Color(0xFF794418).copy(alpha = 0.65f),
                    radius = size * 0.055f,
                    center = center
                )
            }
        }
    }

    private fun DrawScope.drawWaterHazardTile(
        pos: Offset,
        size: Float,
        corner: CornerRadius,
        animPhase: Float
    ) {
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF29B6F6), Color(0xFF0277BD)),
                startY = pos.y,
                endY = pos.y + size
            ),
            topLeft = pos,
            size = Size(size, size),
            cornerRadius = corner
        )
        drawRoundRect(
            color = Color(0xFF01579B),
            topLeft = pos,
            size = Size(size, size),
            cornerRadius = corner,
            style = Stroke(width = 3.5f)
        )
        // Animated water waves
        val waveShift = sin(animPhase * 6.28f) * (size * 0.06f)
        for (row in 1..2) {
            val y = pos.y + size * (0.34f * row)
            val wavePath = Path().apply {
                moveTo(pos.x + size * 0.18f + waveShift, y)
                quadraticTo(pos.x + size * 0.35f, y - size * 0.07f, pos.x + size * 0.52f, y)
                quadraticTo(pos.x + size * 0.69f, y + size * 0.07f, pos.x + size * 0.82f + waveShift, y)
            }
            drawPath(
                path = wavePath,
                color = Color.White.copy(alpha = 0.65f),
                style = Stroke(width = 3.5f, cap = StrokeCap.Round)
            )
        }
    }

    private fun DrawScope.drawStoneBlockTile(
        pos: Offset,
        size: Float,
        corner: CornerRadius
    ) {
        // Dark stone base bevel
        drawRoundRect(
            color = Color(0xFF455A64),
            topLeft = Offset(pos.x, pos.y + size * 0.07f),
            size = Size(size, size * 0.93f),
            cornerRadius = corner
        )
        // Sculpted stone top
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFCFD8DC), Color(0xFF90A4AE)),
                startY = pos.y,
                endY = pos.y + size
            ),
            topLeft = pos,
            size = Size(size, size * 0.90f),
            cornerRadius = corner
        )
        drawRoundRect(
            color = Color(0xFF37474F),
            topLeft = pos,
            size = Size(size, size * 0.92f),
            cornerRadius = corner,
            style = Stroke(width = 3f)
        )
        // Cartoon stone crack details
        val crack = Path().apply {
            moveTo(pos.x + size * 0.28f, pos.y + size * 0.25f)
            lineTo(pos.x + size * 0.45f, pos.y + size * 0.44f)
            lineTo(pos.x + size * 0.36f, pos.y + size * 0.62f)
        }
        drawPath(
            path = crack,
            color = Color(0xFF546E7A),
            style = Stroke(width = 2.8f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }

    private fun DrawScope.drawSpikedBushObstacle(
        pos: Offset,
        size: Float,
        animPhase: Float
    ) {
        val center = Offset(pos.x + size * 0.5f, pos.y + size * 0.48f)
        val radius = size * 0.32f

        // Bush foliage puffs
        drawCircle(color = Color(0xFF1B5E20), radius = radius * 1.05f, center = center)
        drawCircle(color = Color(0xFF2E7D32), radius = radius * 0.85f, center = Offset(center.x - size * 0.1f, center.y - size * 0.05f))
        drawCircle(color = Color(0xFF388E3C), radius = radius * 0.80f, center = Offset(center.x + size * 0.1f, center.y - size * 0.04f))

        // Sharp cartoon thorns radiating out
        for (i in 0 until 8) {
            val angle = (i * 45f + animPhase * 8f) * (Math.PI / 180.0)
            val innerR = radius * 0.65f
            val outerR = radius * 1.25f
            val tip = Offset(
                center.x + (cos(angle) * outerR).toFloat(),
                center.y + (sin(angle) * outerR).toFloat()
            )
            val baseLeft = Offset(
                center.x + (cos(angle - 0.22) * innerR).toFloat(),
                center.y + (sin(angle - 0.22) * innerR).toFloat()
            )
            val baseRight = Offset(
                center.x + (cos(angle + 0.22) * innerR).toFloat(),
                center.y + (sin(angle + 0.22) * innerR).toFloat()
            )
            val spikePath = Path().apply {
                moveTo(tip.x, tip.y)
                lineTo(baseLeft.x, baseLeft.y)
                lineTo(baseRight.x, baseRight.y)
                close()
            }
            drawPath(path = spikePath, color = Color(0xFFFF7043))
        }
    }

    private fun DrawScope.drawLockedGateObstacle(
        pos: Offset,
        size: Float
    ) {
        val gateLeft = pos.x + size * 0.16f
        val gateRight = pos.x + size * 0.84f
        val gateTop = pos.y + size * 0.20f
        val gateBottom = pos.y + size * 0.78f

        // Iron horizontal crossbars
        drawLine(
            color = Color(0xFF37474F),
            start = Offset(gateLeft, gateTop + size * 0.12f),
            end = Offset(gateRight, gateTop + size * 0.12f),
            strokeWidth = 6f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color(0xFF37474F),
            start = Offset(gateLeft, gateBottom - size * 0.12f),
            end = Offset(gateRight, gateBottom - size * 0.12f),
            strokeWidth = 6f,
            cap = StrokeCap.Round
        )

        // Vertical iron bars
        for (i in 0..3) {
            val x = gateLeft + (gateRight - gateLeft) * (i / 3f)
            drawLine(
                color = Color(0xFF455A64),
                start = Offset(x, gateTop),
                end = Offset(x, gateBottom),
                strokeWidth = 5.5f,
                cap = StrokeCap.Round
            )
        }

        // Golden Padlock in the center
        val center = Offset(pos.x + size * 0.5f, pos.y + size * 0.52f)
        drawArc(
            color = Color(0xFFFFECE6),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(center.x - size * 0.10f, center.y - size * 0.20f),
            size = Size(size * 0.20f, size * 0.20f),
            style = Stroke(width = 5f)
        )
        drawRoundRect(
            color = Color(0xFFFFD600),
            topLeft = Offset(center.x - size * 0.14f, center.y - size * 0.08f),
            size = Size(size * 0.28f, size * 0.24f),
            cornerRadius = CornerRadius(6f, 6f)
        )
        drawCircle(
            color = Color(0xFF4E342E),
            radius = size * 0.035f,
            center = Offset(center.x, center.y + size * 0.03f)
        )
    }

    private fun DrawScope.drawRedDoghouse(
        pos: Offset,
        size: Float,
        isPathSolved: Boolean
    ) {
        val houseLeft = pos.x + size * 0.18f
        val houseRight = pos.x + size * 0.82f
        val houseTop = pos.y + size * 0.36f
        val houseBottom = pos.y + size * 0.84f

        // House walls
        drawRoundRect(
            color = Color(0xFFFFF3E0),
            topLeft = Offset(houseLeft, houseTop),
            size = Size(houseRight - houseLeft, houseBottom - houseTop),
            cornerRadius = CornerRadius(6f, 6f)
        )
        drawRoundRect(
            color = Color(0xFF8D4E15),
            topLeft = Offset(houseLeft, houseTop),
            size = Size(houseRight - houseLeft, houseBottom - houseTop),
            cornerRadius = CornerRadius(6f, 6f),
            style = Stroke(width = 3f)
        )

        // Arched Doorway (glows warm gold when connected!)
        val doorWidth = size * 0.28f
        val doorHeight = size * 0.32f
        val doorLeft = pos.x + (size - doorWidth) * 0.5f
        val doorTop = houseBottom - doorHeight
        drawRoundRect(
            color = if (isPathSolved) Color(0xFFFFEA00) else Color(0xFF3E2723),
            topLeft = Offset(doorLeft, doorTop),
            size = Size(doorWidth, doorHeight),
            cornerRadius = CornerRadius(doorWidth * 0.5f, doorWidth * 0.5f)
        )

        // Cozy Red Pitched Roof
        val roofPath = Path().apply {
            moveTo(pos.x + size * 0.5f, pos.y + size * 0.10f)
            lineTo(pos.x + size * 0.10f, houseTop + size * 0.05f)
            lineTo(pos.x + size * 0.90f, houseTop + size * 0.05f)
            close()
        }
        drawPath(path = roofPath, color = Color(0xFFE53935))
        drawPath(
            path = roofPath,
            color = Color(0xFF8E0000),
            style = Stroke(width = 3.5f, join = StrokeJoin.Round)
        )

        // White Bone Sign Above Door
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(pos.x + size * 0.36f, houseTop + size * 0.04f),
            size = Size(size * 0.28f, size * 0.09f),
            cornerRadius = CornerRadius(8f, 8f)
        )
    }

    fun DrawScope.drawCuteBrownPuppy(
        tileTopLeft: Offset,
        tileSize: Float,
        animPhase: Float,
        isRescuedOrWalking: Boolean
    ) {
        val trembleX = if (!isRescuedOrWalking) sin(animPhase * 18f) * 2.2f else 0f
        val bounceY = if (isRescuedOrWalking) kotlin.math.abs(sin(animPhase * 12f)) * (-tileSize * 0.08f) else 0f
        val center = Offset(
            tileTopLeft.x + tileSize * 0.5f + trembleX,
            tileTopLeft.y + tileSize * 0.48f + bounceY
        )
        val r = tileSize * 0.28f

        // Puppy Body & Paws
        drawCircle(
            color = Color(0xFFA16638),
            radius = r * 0.78f,
            center = Offset(center.x, center.y + r * 0.55f)
        )
        // Red Collar & Gold Tag
        drawLine(
            color = Color(0xFFE53935),
            start = Offset(center.x - r * 0.55f, center.y + r * 0.25f),
            end = Offset(center.x + r * 0.55f, center.y + r * 0.25f),
            strokeWidth = 5f,
            cap = StrokeCap.Round
        )
        drawCircle(
            color = Color(0xFFFFD600),
            radius = r * 0.18f,
            center = Offset(center.x, center.y + r * 0.34f)
        )

        // Floppy Dark Brown Ears
        drawRoundRect(
            color = Color(0xFF5D3416),
            topLeft = Offset(center.x - r * 1.15f, center.y - r * 0.55f),
            size = Size(r * 0.45f, r * 0.95f),
            cornerRadius = CornerRadius(r * 0.25f, r * 0.25f)
        )
        drawRoundRect(
            color = Color(0xFF5D3416),
            topLeft = Offset(center.x + r * 0.70f, center.y - r * 0.55f),
            size = Size(r * 0.45f, r * 0.95f),
            cornerRadius = CornerRadius(r * 0.25f, r * 0.25f)
        )

        // Puppy Head
        drawCircle(
            color = Color(0xFFB87442),
            radius = r,
            center = Offset(center.x, center.y - r * 0.12f)
        )
        // Light Tan Muzzle Patch
        drawCircle(
            color = Color(0xFFFFE0B2),
            radius = r * 0.52f,
            center = Offset(center.x, center.y + r * 0.06f)
        )

        // Big Glossy Puppy Eyes
        val eyeY = center.y - r * 0.22f
        val leftEyeX = center.x - r * 0.38f
        val rightEyeX = center.x + r * 0.38f
        drawCircle(color = Color(0xFF212121), radius = r * 0.18f, center = Offset(leftEyeX, eyeY))
        drawCircle(color = Color(0xFF212121), radius = r * 0.18f, center = Offset(rightEyeX, eyeY))
        drawCircle(color = Color.White, radius = r * 0.07f, center = Offset(leftEyeX - 2f, eyeY - 2f))
        drawCircle(color = Color.White, radius = r * 0.07f, center = Offset(rightEyeX - 2f, eyeY - 2f))

        // Worried Eyebrows vs Happy Arches
        if (!isRescuedOrWalking) {
            drawLine(
                color = Color(0xFF4E2A10),
                start = Offset(leftEyeX - r * 0.20f, eyeY - r * 0.20f),
                end = Offset(leftEyeX + r * 0.18f, eyeY - r * 0.34f),
                strokeWidth = 3f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFF4E2A10),
                start = Offset(rightEyeX - r * 0.18f, eyeY - r * 0.34f),
                end = Offset(rightEyeX + r * 0.20f, eyeY - r * 0.20f),
                strokeWidth = 3f,
                cap = StrokeCap.Round
            )
            // Little worried blue sweat drop
            drawCircle(
                color = Color(0xFF40C4FF),
                radius = r * 0.15f,
                center = Offset(center.x + r * 0.85f, center.y - r * 0.65f)
            )
        }

        // Cute Button Nose
        drawCircle(
            color = Color(0xFF3E2723),
            radius = r * 0.16f,
            center = Offset(center.x, center.y - r * 0.02f)
        )
    }

    private fun DrawScope.drawSlideArrowMarkers(
        pos: Offset,
        size: Float,
        directions: List<Direction>,
        animPhase: Float
    ) {
        val bounce = sin(animPhase * 6.28f) * (size * 0.03f)
        val arrowColor = Color(0xFFFFEA00)
        val center = Offset(pos.x + size * 0.5f, pos.y + size * 0.48f)

        directions.forEach { dir ->
            val tip = when (dir) {
                Direction.NORTH -> Offset(center.x, pos.y + size * 0.09f - bounce)
                Direction.SOUTH -> Offset(center.x, pos.y + size * 0.87f + bounce)
                Direction.WEST -> Offset(pos.x + size * 0.09f - bounce, center.y)
                Direction.EAST -> Offset(pos.x + size * 0.91f + bounce, center.y)
            }
            val wing = size * 0.09f
            val path = Path().apply {
                moveTo(tip.x, tip.y)
                when (dir) {
                    Direction.NORTH -> {
                        lineTo(tip.x - wing, tip.y + wing)
                        lineTo(tip.x + wing, tip.y + wing)
                    }
                    Direction.SOUTH -> {
                        lineTo(tip.x - wing, tip.y - wing)
                        lineTo(tip.x + wing, tip.y - wing)
                    }
                    Direction.WEST -> {
                        lineTo(tip.x + wing, tip.y - wing)
                        lineTo(tip.x + wing, tip.y + wing)
                    }
                    Direction.EAST -> {
                        lineTo(tip.x - wing, tip.y - wing)
                        lineTo(tip.x - wing, tip.y + wing)
                    }
                }
                close()
            }
            drawPath(path = path, color = arrowColor)
            drawPath(path = path, color = Color(0xFF542A08), style = Stroke(width = 2f))
        }
    }
}
