package com.example.ui.components

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.PowerUpSlot
import com.example.model.PowerUpType
import com.example.ui.theme.StarGold
import com.example.ui.theme.WoodBannerDark
import com.example.ui.theme.WoodBannerLight
import com.example.ui.theme.WoodBannerMid
import com.example.ui.theme.WoodBorderDeep

@Composable
fun BottomPowerUpTray(
    statusBannerText: String,
    powerUps: List<PowerUpSlot>,
    selectedPowerUp: PowerUpType?,
    showHandPointer: Boolean,
    onPowerUpClick: (PowerUpType) -> Unit,
    onToggleHandGuide: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Interactive Tip & Hand Guide Toggle Pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xDD274919))
                .border(1.5.dp, Color(0xFFA7F3D0), RoundedCornerShape(14.dp))
                .padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = statusBannerText,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = Color(0xFFFFFBEB),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
                    .testTag("status_banner_text")
            )

            // Toggle button for the Glowing Hand Pointer overlay
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (showHandPointer) Color(0xFF0288D1) else Color(0xFF455A64)
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                    .clickable(onClick = onToggleHandGuide)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
                    .testTag("toggle_hand_pointer_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.TouchApp,
                    contentDescription = "Toggle Glowing Hand Pointer",
                    tint = Color(0xFFFFEA00),
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = if (showHandPointer) "Hand: ON" else "Hand: OFF",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color.White,
                        fontSize = 10.5.sp
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // 2. Wooden Power-Ups & Extra Blocks Tray
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(8.dp, RoundedCornerShape(22.dp))
                .clip(RoundedCornerShape(22.dp))
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(WoodBannerLight, WoodBannerMid, WoodBannerDark)
                    )
                )
                .border(3.dp, WoodBorderDeep, RoundedCornerShape(22.dp))
                .padding(horizontal = 10.dp, vertical = 8.dp)
                .testTag("bottom_powerup_tray")
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                powerUps.forEach { slot ->
                    val isSelected = selectedPowerUp == slot.type
                    PowerUpSlotItem(
                        slot = slot,
                        isSelected = isSelected,
                        onClick = { onPowerUpClick(slot.type) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PowerUpSlotItem(
    slot: PowerUpSlot,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val hasRemaining = slot.count > 0
    val cardBorderColor = when {
        isSelected -> Color(0xFF00E5FF)
        hasRemaining -> Color(0xFFFFE082)
        else -> Color(0xFF8D6E63)
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 2.dp)
            .testTag("powerup_${slot.type.name}")
    ) {
        Box(
            contentAlignment = Alignment.TopEnd
        ) {
            // Rounded Cartoon Power-Up Card
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .shadow(if (isSelected) 6.dp else 3.dp, RoundedCornerShape(16.dp))
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        brush = Brush.verticalGradient(
                            colors = if (isSelected) {
                                listOf(Color(0xFF80D8FF), Color(0xFF0277BD))
                            } else {
                                listOf(Color(0xFFFFF8E1), Color(0xFFFFCC80))
                            }
                        )
                    )
                    .border(
                        width = if (isSelected) 3.dp else 2.5.dp,
                        color = cardBorderColor,
                        shape = RoundedCornerShape(16.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                PowerUpCartoonIcon(
                    type = slot.type,
                    modifier = Modifier.size(36.dp)
                )
            }

            // Numeric Badge ("x2", "x1")
            Box(
                modifier = Modifier
                    .offset(x = 5.dp, y = (-4).dp)
                    .clip(CircleShape)
                    .background(
                        if (hasRemaining) Color(0xFFE53935) else Color(0xFF78909C)
                    )
                    .border(2.dp, Color.White, CircleShape)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
                    .testTag("powerup_badge_${slot.type.name}"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "x${slot.count}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(3.dp))

        Text(
            text = slot.type.title,
            style = MaterialTheme.typography.labelSmall.copy(
                color = if (isSelected) StarGold else Color(0xFFFFF8E1),
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.sp,
                shadow = Shadow(
                    color = WoodBorderDeep,
                    offset = Offset(1f, 1.5f),
                    blurRadius = 1.5f
                )
            )
        )
    }
}

@Composable
private fun PowerUpCartoonIcon(
    type: PowerUpType,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        when (type) {
            PowerUpType.HAMMER -> {
                // Wooden handle
                drawLine(
                    color = Color(0xFF8D4E15),
                    start = Offset(w * 0.25f, h * 0.80f),
                    end = Offset(w * 0.68f, h * 0.35f),
                    strokeWidth = w * 0.16f,
                    cap = StrokeCap.Round
                )
                // Steel hammer head
                drawRoundRect(
                    color = Color(0xFF546E7A),
                    topLeft = Offset(w * 0.36f, h * 0.14f),
                    size = Size(w * 0.50f, h * 0.32f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                drawRoundRect(
                    color = Color(0xFFCFD8DC),
                    topLeft = Offset(w * 0.40f, h * 0.18f),
                    size = Size(w * 0.42f, h * 0.14f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
            }
            PowerUpType.BRIDGE -> {
                // Water underneath
                drawRoundRect(
                    color = Color(0xFF29B6F6),
                    topLeft = Offset(w * 0.10f, h * 0.16f),
                    size = Size(w * 0.80f, h * 0.68f),
                    cornerRadius = CornerRadius(8f, 8f)
                )
                // Wooden bridge planks
                for (i in 0..2) {
                    val x = w * (0.20f + i * 0.22f)
                    drawRoundRect(
                        color = Color(0xFFC68346),
                        topLeft = Offset(x, h * 0.22f),
                        size = Size(w * 0.16f, h * 0.56f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                }
                // Bridge side rails
                drawLine(
                    color = Color(0xFF6D3B0E),
                    start = Offset(w * 0.14f, h * 0.25f),
                    end = Offset(w * 0.86f, h * 0.25f),
                    strokeWidth = 4f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Color(0xFF6D3B0E),
                    start = Offset(w * 0.14f, h * 0.75f),
                    end = Offset(w * 0.86f, h * 0.75f),
                    strokeWidth = 4f,
                    cap = StrokeCap.Round
                )
            }
            PowerUpType.KEY -> {
                // Golden Key bow
                drawCircle(
                    color = Color(0xFFFFB300),
                    radius = w * 0.22f,
                    center = Offset(w * 0.34f, h * 0.50f),
                    style = Stroke(width = w * 0.12f)
                )
                // Key shaft & teeth
                drawLine(
                    color = Color(0xFFFFB300),
                    start = Offset(w * 0.52f, h * 0.50f),
                    end = Offset(w * 0.88f, h * 0.50f),
                    strokeWidth = w * 0.12f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Color(0xFFFFB300),
                    start = Offset(w * 0.72f, h * 0.50f),
                    end = Offset(w * 0.72f, h * 0.72f),
                    strokeWidth = w * 0.10f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Color(0xFFFFB300),
                    start = Offset(w * 0.85f, h * 0.50f),
                    end = Offset(w * 0.85f, h * 0.72f),
                    strokeWidth = w * 0.10f,
                    cap = StrokeCap.Round
                )
            }
            PowerUpType.EXTRA_PATH -> {
                // Mini Grass & Crossroads Block
                drawRoundRect(
                    color = Color(0xFF66BB6A),
                    topLeft = Offset(w * 0.12f, h * 0.12f),
                    size = Size(w * 0.76f, h * 0.76f),
                    cornerRadius = CornerRadius(8f, 8f)
                )
                drawLine(
                    color = Color(0xFFD7995B),
                    start = Offset(w * 0.50f, h * 0.12f),
                    end = Offset(w * 0.50f, h * 0.88f),
                    strokeWidth = w * 0.28f
                )
                drawLine(
                    color = Color(0xFFD7995B),
                    start = Offset(w * 0.12f, h * 0.50f),
                    end = Offset(w * 0.88f, h * 0.50f),
                    strokeWidth = w * 0.28f
                )
            }
        }
    }
}
