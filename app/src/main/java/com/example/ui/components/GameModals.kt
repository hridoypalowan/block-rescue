package com.example.ui.components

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.LevelRepository
import com.example.ui.theme.CreamPanelBg
import com.example.ui.theme.RetryGreenBottom
import com.example.ui.theme.StarGold
import com.example.ui.theme.WoodBannerDark
import com.example.ui.theme.WoodBannerMid
import com.example.ui.theme.WoodBorderDeep

@Composable
fun RescueVictoryDialog(
    levelNumber: Int,
    starsEarned: Int,
    movesUsed: Int,
    maxMoves: Int,
    onReplayClick: () -> Unit,
    onNextLevelClick: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(CreamPanelBg)
                .border(4.dp, WoodBorderDeep, RoundedCornerShape(26.dp))
                .padding(20.dp)
                .testTag("victory_dialog"),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "🐶 PUPPY RESCUED! 🏠",
                style = MaterialTheme.typography.headlineMedium.copy(
                    color = WoodBorderDeep,
                    fontWeight = FontWeight.Bold
                ),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Barnaby made it safely to his cozy red doghouse on Level $levelNumber!",
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = WoodBannerDark
                ),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Stars Earned Row
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (i in 1..3) {
                    val filled = i <= starsEarned
                    Icon(
                        imageVector = if (filled) Icons.Filled.Star else Icons.Outlined.StarOutline,
                        contentDescription = "Star $i",
                        tint = if (filled) StarGold else Color(0xFFB0BEC5),
                        modifier = Modifier.size(40.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Completed in $movesUsed / $maxMoves Moves",
                style = MaterialTheme.typography.labelLarge.copy(
                    color = RetryGreenBottom
                )
            )

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onReplayClick,
                    colors = ButtonDefaults.buttonColors(containerColor = WoodBannerMid),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("victory_replay_button")
                ) {
                    Text("Replay")
                }
                Button(
                    onClick = onNextLevelClick,
                    colors = ButtonDefaults.buttonColors(containerColor = RetryGreenBottom),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("victory_next_button")
                ) {
                    Text("Next Level")
                }
            }
        }
    }
}

@Composable
fun LevelSelectDialog(
    currentLevelNumber: Int,
    completedLevels: Set<Int>,
    onSelectLevel: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(CreamPanelBg)
                .border(4.dp, WoodBorderDeep, RoundedCornerShape(24.dp))
                .padding(18.dp)
                .testTag("level_select_dialog"),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Choose Rescue Level",
                style = MaterialTheme.typography.headlineMedium.copy(
                    color = WoodBorderDeep
                )
            )
            Spacer(modifier = Modifier.height(12.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                LevelRepository.levels.forEach { level ->
                    val isCurrent = level.levelNumber == currentLevelNumber
                    val isDone = level.levelNumber in completedLevels

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = if (isCurrent) {
                                        listOf(Color(0xFFFFECB3), Color(0xFFFFD54F))
                                    } else {
                                        listOf(Color.White, Color(0xFFF5F5F5))
                                    }
                                )
                            )
                            .border(
                                width = if (isCurrent) 2.5.dp else 1.5.dp,
                                color = if (isCurrent) WoodBannerDark else Color(0xFFD7CCC8),
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { onSelectLevel(level.levelNumber) }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("select_level_${level.levelNumber}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Level ${level.levelNumber}: ${level.title}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = WoodBorderDeep,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = level.subtitle,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = WoodBannerDark,
                                    fontSize = 11.5.sp
                                )
                            )
                        }
                        if (isDone) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Completed",
                                tint = RetryGreenBottom,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = WoodBannerDark),
                modifier = Modifier.testTag("close_level_select_button")
            ) {
                Text("Back to Board")
            }
        }
    }
}
