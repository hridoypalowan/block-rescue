package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.RotateLeft
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.HintAmberBottom
import com.example.ui.theme.HintAmberTop
import com.example.ui.theme.RetryGreenBottom
import com.example.ui.theme.RetryGreenTop
import com.example.ui.theme.StarGold
import com.example.ui.theme.WoodBannerDark
import com.example.ui.theme.WoodBannerLight
import com.example.ui.theme.WoodBannerMid
import com.example.ui.theme.WoodBorderDeep

@Composable
fun TopGameBanner(
    levelNumber: Int,
    starsFilled: Int,
    movesUsed: Int,
    maxMoves: Int,
    onLevelBadgeClick: () -> Unit,
    onRetryClick: () -> Unit,
    onHintClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "hud_glow")
    val bulbPulse by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(750),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bulb_pulse"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Playful Rounded Wooden Banner with "BLOCK RESCUE!" Title
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(6.dp, RoundedCornerShape(22.dp))
                .clip(RoundedCornerShape(22.dp))
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(WoodBannerLight, WoodBannerMid, WoodBannerDark)
                    )
                )
                .border(3.dp, WoodBorderDeep, RoundedCornerShape(22.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Decorative Left Nail / Paw Medallion
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF6D3B0E))
                        .border(2.dp, Color(0xFFFFD584), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "🐾",
                        fontSize = 13.sp
                    )
                }

                // Bubbly Colorful "BLOCK RESCUE!" Title
                BubblyGameTitle()

                // Clickable Level Pill ("Level 42")
                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0xFF42A5F5), Color(0xFF1565C0))
                            )
                        )
                        .border(2.dp, Color.White, RoundedCornerShape(14.dp))
                        .clickable(onClick = onLevelBadgeClick)
                        .padding(horizontal = 9.dp, vertical = 5.dp)
                        .testTag("level_select_button"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Level $levelNumber",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = Color.White,
                            fontSize = 13.sp,
                            shadow = Shadow(
                                color = Color(0xFF0D47A1),
                                offset = Offset(1f, 2f),
                                blurRadius = 2f
                            )
                        )
                    )
                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowDown,
                        contentDescription = "Select Level",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // 2. HUD Row: Star Rating Progress Bar (2/3 stars) | MOVES: 5 / 12 | RETRY | HINT
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Star Rating Progress Bar (2 out of 3 stars filled)
            StarRatingProgressBar(
                starsFilled = starsFilled,
                modifier = Modifier
                    .weight(1.05f)
                    .testTag("star_rating_bar")
            )

            // Move Counter Pill ("MOVES: 5 / 12")
            Box(
                modifier = Modifier
                    .weight(1.1f)
                    .height(42.dp)
                    .shadow(4.dp, RoundedCornerShape(14.dp))
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF6D3B10), Color(0xFF472407))
                        )
                    )
                    .border(2.dp, Color(0xFFFFCA62), RoundedCornerShape(14.dp))
                    .padding(horizontal = 8.dp)
                    .testTag("moves_counter_badge"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "MOVES: $movesUsed / $maxMoves",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = Color(0xFFFFF8E1),
                        fontSize = 12.5.sp,
                        letterSpacing = 0.3.sp,
                        shadow = Shadow(
                            color = Color.Black,
                            offset = Offset(1f, 2f),
                            blurRadius = 2f
                        )
                    ),
                    maxLines = 1
                )
            }

            // RETRY Button with Curved Arrow
            CartoonActionButton(
                label = "RETRY",
                icon = Icons.AutoMirrored.Filled.RotateLeft,
                topColor = RetryGreenTop,
                bottomColor = RetryGreenBottom,
                borderColor = Color(0xFFDCFCE7),
                iconTint = Color.White,
                onClick = onRetryClick,
                modifier = Modifier.testTag("retry_button")
            )

            // HINT Button with Glowing Lightbulb
            CartoonActionButton(
                label = "HINT",
                icon = Icons.Filled.Lightbulb,
                topColor = HintAmberTop,
                bottomColor = HintAmberBottom,
                borderColor = Color(0xFFFEF08A),
                iconTint = Color(0xFFFFFDE7),
                iconScale = bulbPulse,
                onClick = onHintClick,
                modifier = Modifier.testTag("hint_button")
            )
        }
    }
}

@Composable
private fun BubblyGameTitle() {
    val titleColors = listOf(
        Color(0xFFFFEA00), // B
        Color(0xFFFF9100), // L
        Color(0xFFFF5252), // O
        Color(0xFF40C4FF), // C
        Color(0xFF69F0AE), // K
        Color.White,       // space
        Color(0xFFFFEA00), // R
        Color(0xFFFF6E40), // E
        Color(0xFFFFD740), // S
        Color(0xFF40C4FF), // C
        Color(0xFFFF80AB), // U
        Color(0xFF69F0AE), // E
        Color(0xFFFFEA00)  // !
    )
    val text = "BLOCK RESCUE!"
    val annotated = buildAnnotatedString {
        text.forEachIndexed { index, ch ->
            withStyle(
                SpanStyle(
                    color = titleColors.getOrElse(index) { Color.Yellow },
                    fontWeight = FontWeight.Bold
                )
            ) {
                append(ch)
            }
        }
    }

    Box(contentAlignment = Alignment.Center) {
        // Dark 3D drop outline layer
        Text(
            text = text,
            style = TextStyle(
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 21.sp,
                color = WoodBorderDeep,
                letterSpacing = 0.8.sp,
                shadow = Shadow(
                    color = Color(0xFF2B1200),
                    offset = Offset(2f, 4f),
                    blurRadius = 3f
                )
            )
        )
        // Bright multi-colored bubbly front layer
        Text(
            text = annotated,
            style = TextStyle(
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 21.sp,
                letterSpacing = 0.8.sp,
                shadow = Shadow(
                    color = WoodBorderDeep,
                    offset = Offset(1.5f, 2.5f),
                    blurRadius = 1.5f
                )
            ),
            modifier = Modifier.testTag("game_title_banner")
        )
    }
}

@Composable
private fun StarRatingProgressBar(
    starsFilled: Int,
    modifier: Modifier = Modifier
) {
    val progressFraction = (starsFilled / 3f).coerceIn(0.15f, 1f)

    Box(
        modifier = modifier
            .height(42.dp)
            .shadow(4.dp, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF472407))
            .border(2.dp, Color(0xFFFFCA62), RoundedCornerShape(14.dp))
            .padding(horizontal = 6.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // 3 Sculpted Cartoon Stars
            Row(
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (i in 1..3) {
                    val isFilled = i <= starsFilled
                    Icon(
                        imageVector = if (isFilled) Icons.Filled.Star else Icons.Outlined.StarOutline,
                        contentDescription = if (isFilled) "Filled Star $i" else "Empty Star $i",
                        tint = if (isFilled) StarGold else Color(0xFF9E7B56),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            // Golden progress bar track
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF2B1402))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progressFraction)
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color(0xFFFF9800), StarGold, Color(0xFFFFF59D))
                            )
                        )
                )
            }
        }
    }
}

@Composable
private fun CartoonActionButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    topColor: Color,
    bottomColor: Color,
    borderColor: Color,
    iconTint: Color,
    iconScale: Float = 1f,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .shadow(4.dp, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(topColor, bottomColor)
                )
            )
            .border(2.dp, borderColor, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = iconTint,
            modifier = Modifier
                .size(18.dp)
                .scale(iconScale)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                shadow = Shadow(
                    color = Color.Black.copy(alpha = 0.65f),
                    offset = Offset(1f, 1.5f),
                    blurRadius = 1.5f
                )
            )
        )
    }
}
