package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke

@Composable
fun LandscapeBackground(
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "landscape_anim")
    val cloudDrift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 26000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "cloud_drift"
    )
    val riverShimmer by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "river_shimmer"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // 1. Bright Blue Sky Gradient
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF28AEFF),
                    Color(0xFF75D5FF),
                    Color(0xFFC8F1FF)
                ),
                startY = 0f,
                endY = h * 0.55f
            ),
            size = Size(w, h)
        )

        // 2. Soft Sun & Glow at Top Right
        val sunCenter = Offset(w * 0.88f, h * 0.10f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0x66FFF59D),
                    Color(0x22FFF59D),
                    Color.Transparent
                ),
                center = sunCenter,
                radius = w * 0.28f
            ),
            center = sunCenter,
            radius = w * 0.28f
        )
        drawCircle(
            color = Color(0xFFFFF176),
            center = sunCenter,
            radius = w * 0.065f
        )

        // 3. Drifting Cartoon Clouds
        val driftOffset1 = (cloudDrift * w * 0.35f) % (w * 1.2f) - w * 0.1f
        val driftOffset2 = ((cloudDrift + 0.45f) * w * 0.25f) % (w * 1.2f) - w * 0.1f
        drawCartoonCloud( center = Offset(w * 0.18f + driftOffset1 * 0.3f, h * 0.12f), scale = w * 0.0011f)
        drawCartoonCloud(center = Offset(w * 0.72f - driftOffset2 * 0.25f, h * 0.17f), scale = w * 0.00095f)
        drawCartoonCloud(center = Offset(w * 0.45f + driftOffset1 * 0.15f, h * 0.24f), scale = w * 0.0008f)

        // 4. Distant Soft-Focus Blue-Green Mountains
        val distantHillPath = Path().apply {
            moveTo(0f, h * 0.42f)
            quadraticTo(w * 0.25f, h * 0.32f, w * 0.55f, h * 0.40f)
            quadraticTo(w * 0.82f, h * 0.46f, w, h * 0.35f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            path = distantHillPath,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF8CE27E), Color(0xFF62C357)),
                startY = h * 0.32f,
                endY = h * 0.65f
            )
        )

        // 5. Midground Rolling Green Hills (Left & Right)
        val leftHillPath = Path().apply {
            moveTo(0f, h * 0.48f)
            quadraticTo(w * 0.32f, h * 0.39f, w * 0.68f, h * 0.54f)
            lineTo(w * 0.68f, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            path = leftHillPath,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF7ED957), Color(0xFF4CAF29)),
                startY = h * 0.40f,
                endY = h * 0.85f
            )
        )

        val rightHillPath = Path().apply {
            moveTo(w * 0.25f, h * 0.56f)
            quadraticTo(w * 0.70f, h * 0.42f, w, h * 0.50f)
            lineTo(w, h)
            lineTo(w * 0.25f, h)
            close()
        }
        drawPath(
            path = rightHillPath,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF6CCB46), Color(0xFF3B941E)),
                startY = h * 0.44f,
                endY = h * 0.90f
            )
        )

        // 6. Winding Sparkling River Through the Valley
        val riverBankPath = Path().apply {
            moveTo(w * 0.54f, h * 0.40f)
            cubicTo(
                w * 0.35f, h * 0.55f,
                w * 0.78f, h * 0.72f,
                w * 0.40f, h
            )
            lineTo(w * 0.68f, h)
            cubicTo(
                w * 0.94f, h * 0.72f,
                w * 0.48f, h * 0.55f,
                w * 0.64f, h * 0.40f
            )
            close()
        }
        drawPath(
            path = riverBankPath,
            color = Color(0xFFE6C280)
        )

        val riverWaterPath = Path().apply {
            moveTo(w * 0.56f, h * 0.40f)
            cubicTo(
                w * 0.38f, h * 0.55f,
                w * 0.80f, h * 0.72f,
                w * 0.44f, h
            )
            lineTo(w * 0.64f, h)
            cubicTo(
                w * 0.90f, h * 0.72f,
                w * 0.46f, h * 0.55f,
                w * 0.62f, h * 0.40f
            )
            close()
        }
        drawPath(
            path = riverWaterPath,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF4FC3F7), Color(0xFF0288D1)),
                startY = h * 0.40f,
                endY = h
            )
        )

        // River ripple highlights
        val rippleAlpha = 0.35f + 0.35f * riverShimmer
        drawLine(
            color = Color.White.copy(alpha = rippleAlpha),
            start = Offset(w * 0.55f, h * 0.46f),
            end = Offset(w * 0.59f, h * 0.46f),
            strokeWidth = 3.5f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color.White.copy(alpha = rippleAlpha),
            start = Offset(w * 0.56f, h * 0.85f),
            end = Offset(w * 0.63f, h * 0.85f),
            strokeWidth = 4.5f,
            cap = StrokeCap.Round
        )

        // 7. Foreground Meadow Floor
        val foregroundMeadow = Path().apply {
            moveTo(0f, h * 0.78f)
            quadraticTo(w * 0.28f, h * 0.73f, w * 0.52f, h * 0.81f)
            quadraticTo(w * 0.78f, h * 0.87f, w, h * 0.77f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            path = foregroundMeadow,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF5AC234), Color(0xFF2E7D18)),
                startY = h * 0.75f,
                endY = h
            )
        )

        // 8. Cartoon Trees & Bushes Framing the Edges
        drawCartoonTree(base = Offset(w * 0.07f, h * 0.46f), scale = w * 0.0012f)
        drawCartoonTree(base = Offset(w * 0.15f, h * 0.43f), scale = w * 0.0009f)
        drawCartoonTree(base = Offset(w * 0.92f, h * 0.48f), scale = w * 0.00125f)
        drawCartoonTree(base = Offset(w * 0.84f, h * 0.44f), scale = w * 0.00085f)
        drawCartoonTree(base = Offset(w * 0.06f, h * 0.82f), scale = w * 0.0011f)
        drawCartoonTree(base = Offset(w * 0.94f, h * 0.80f), scale = w * 0.0011f)

        // Little Meadow Flowers
        val flowerSpots = listOf(
            Offset(w * 0.12f, h * 0.85f) to Color(0xFFFFEB3B),
            Offset(w * 0.22f, h * 0.89f) to Color(0xFFFF80AB),
            Offset(w * 0.82f, h * 0.86f) to Color(0xFFFFFFFF),
            Offset(w * 0.75f, h * 0.91f) to Color(0xFFFFEB3B)
        )
        flowerSpots.forEach { (pos, petalColor) ->
            drawCircle(color = petalColor, radius = 6f, center = pos)
            drawCircle(color = Color(0xFFFF9800), radius = 2.8f, center = pos)
        }
    }
}

private fun DrawScope.drawCartoonCloud(center: Offset, scale: Float) {
    val s = scale * 100f
    val shadowColor = Color(0xFFD6F0FF)
    drawCircle(color = shadowColor, radius = s * 0.36f, center = Offset(center.x - s * 0.32f, center.y + s * 0.08f))
    drawCircle(color = shadowColor, radius = s * 0.46f, center = Offset(center.x, center.y + s * 0.06f))
    drawCircle(color = shadowColor, radius = s * 0.34f, center = Offset(center.x + s * 0.34f, center.y + s * 0.08f))

    drawCircle(color = Color.White, radius = s * 0.36f, center = Offset(center.x - s * 0.32f, center.y))
    drawCircle(color = Color.White, radius = s * 0.48f, center = Offset(center.x, center.y - s * 0.08f))
    drawCircle(color = Color.White, radius = s * 0.35f, center = Offset(center.x + s * 0.34f, center.y))
    drawRoundRect(
        color = Color.White,
        topLeft = Offset(center.x - s * 0.55f, center.y - s * 0.05f),
        size = Size(s * 1.1f, s * 0.38f),
        cornerRadius = CornerRadius(s * 0.2f, s * 0.2f)
    )
}

private fun DrawScope.drawCartoonTree(base: Offset, scale: Float) {
    val s = scale * 100f
    // Trunk
    drawRoundRect(
        color = Color(0xFF795548),
        topLeft = Offset(base.x - s * 0.10f, base.y - s * 0.42f),
        size = Size(s * 0.20f, s * 0.45f),
        cornerRadius = CornerRadius(6f, 6f)
    )
    // Canopy layers
    drawCircle(
        color = Color(0xFF2E7D32),
        radius = s * 0.36f,
        center = Offset(base.x, base.y - s * 0.56f)
    )
    drawCircle(
        color = Color(0xFF43A047),
        radius = s * 0.30f,
        center = Offset(base.x - s * 0.12f, base.y - s * 0.66f)
    )
    drawCircle(
        color = Color(0xFF66BB6A),
        radius = s * 0.26f,
        center = Offset(base.x + s * 0.08f, base.y - s * 0.74f)
    )
}
