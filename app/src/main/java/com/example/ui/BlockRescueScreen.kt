package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.BottomPowerUpTray
import com.example.ui.components.LandscapeBackground
import com.example.ui.components.LevelSelectDialog
import com.example.ui.components.PuzzleBoardCanvas
import com.example.ui.components.RescueVictoryDialog
import com.example.ui.components.TopGameBanner
import com.example.viewmodel.GameViewModel

@Composable
fun BlockRescueScreen(
    viewModel: GameViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("block_rescue_root")
    ) {
        // 1. Full-Bleed Illustrated 2D Cartoon Natural Landscape Background
        LandscapeBackground()

        // 2. Main Straight-On 2D Mobile Game Interface
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 540.dp)
                .align(Alignment.Center)
                .padding(vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Rounded Banner ("BLOCK RESCUE!", "Level 42", 2/3 Stars, "MOVES: 5 / 12", RETRY, HINT)
            TopGameBanner(
                levelNumber = uiState.levelConfig.levelNumber,
                starsFilled = uiState.starsFilled,
                movesUsed = uiState.movesUsed,
                maxMoves = uiState.maxMoves,
                onLevelBadgeClick = { viewModel.toggleLevelSelectModal(true) },
                onRetryClick = { viewModel.retryCurrentLevel() },
                onHintClick = { viewModel.triggerHint() }
            )

            // Center Puzzle Board Area with Responsive Sizing
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                val boardSide = min(maxWidth, maxHeight - 36.dp).coerceAtLeast(220.dp)

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Mini Landmark & Controls Legend Pill Above Board
                    BoardLegendAndQuickMoveRow(
                        isPathComplete = uiState.isPathComplete,
                        onQuickSlideDemoMove = {
                            viewModel.slideTile(
                                uiState.activeHandDemo.fromPos,
                                uiState.activeHandDemo.toPos
                            )
                        },
                        onWalkPathNow = { viewModel.triggerPuppyWalkNow() },
                        modifier = Modifier.widthIn(max = boardSide)
                    )

                    Spacer(modifier = Modifier.height(5.dp))

                    // The 5x5 Interlocking Terrain Block Puzzle Board
                    PuzzleBoardCanvas(
                        gridSize = uiState.levelConfig.gridSize,
                        tiles = uiState.tiles,
                        selectedTilePos = uiState.selectedTilePos,
                        puppyWalkPos = uiState.puppyWalkPos,
                        isPuppyWalking = uiState.isPuppyWalking,
                        isPathComplete = uiState.isPathComplete,
                        showHandPointer = uiState.showHandPointer,
                        handDemo = uiState.activeHandDemo,
                        onTileTapped = { pos -> viewModel.onTileTapped(pos) },
                        onTileSlid = { fromPos, toPos -> viewModel.slideTile(fromPos, toPos) },
                        modifier = Modifier.size(boardSide)
                    )
                }
            }

            // Bottom Tray of Power-Ups & Extra Blocks (Hammer x2, Bridge x1, Gate Key x1, Path Block x2)
            BottomPowerUpTray(
                statusBannerText = uiState.statusBannerText,
                powerUps = uiState.powerUps,
                selectedPowerUp = uiState.selectedPowerUp,
                showHandPointer = uiState.showHandPointer,
                onPowerUpClick = { powerUpType -> viewModel.selectPowerUp(powerUpType) },
                onToggleHandGuide = { viewModel.toggleHandPointerOverlay() }
            )
        }

        // 3. Modals (Rescue Victory & Level Selector)
        if (uiState.showVictoryModal) {
            RescueVictoryDialog(
                levelNumber = uiState.levelConfig.levelNumber,
                starsEarned = uiState.starsFilled,
                movesUsed = uiState.movesUsed,
                maxMoves = uiState.maxMoves,
                onReplayClick = { viewModel.retryCurrentLevel() },
                onNextLevelClick = { viewModel.nextLevel() },
                onDismiss = { viewModel.dismissVictoryModal() }
            )
        }

        if (uiState.showLevelSelectModal) {
            LevelSelectDialog(
                currentLevelNumber = uiState.levelConfig.levelNumber,
                completedLevels = uiState.completedLevels,
                onSelectLevel = { levelNum -> viewModel.selectLevel(levelNum) },
                onDismiss = { viewModel.toggleLevelSelectModal(false) }
            )
        }
    }
}

@Composable
private fun BoardLegendAndQuickMoveRow(
    isPathComplete: Boolean,
    onQuickSlideDemoMove: () -> Unit,
    onWalkPathNow: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Left pill: Drag to Slide / Tap to Rotate
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xCC1E3A12))
                .border(1.dp, Color(0xFF81C784), RoundedCornerShape(12.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.RotateRight,
                contentDescription = "Tap to rotate, drag to slide",
                tint = Color(0xFFFFEE58),
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = "Tap: Rotate • Drag: Slide",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = Color.White,
                    fontSize = 10.5.sp
                )
            )
        }

        // Right pill: Quick-Action Slide button or Walk Path button
        if (isPathComplete) {
            Row(
                modifier = Modifier
                    .shadow(3.dp, RoundedCornerShape(12.dp))
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color(0xFF43A047), Color(0xFF1B5E20))
                        )
                    )
                    .border(1.5.dp, Color(0xFFFFEA00), RoundedCornerShape(12.dp))
                    .clickable(onClick = onWalkPathNow)
                    .padding(horizontal = 9.dp, vertical = 4.dp)
                    .testTag("walk_path_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = "Walk Path",
                    tint = Color(0xFFFFEA00),
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "RESCUE PUPPY!",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.5.sp
                    )
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .shadow(3.dp, RoundedCornerShape(12.dp))
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color(0xFF00B0FF), Color(0xFF006064))
                        )
                    )
                    .border(1.5.dp, Color(0xFF80D8FF), RoundedCornerShape(12.dp))
                    .clickable(onClick = onQuickSlideDemoMove)
                    .padding(horizontal = 9.dp, vertical = 4.dp)
                    .testTag("quick_slide_demo_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.SwapVert,
                    contentDescription = "Slide Guided Block",
                    tint = Color(0xFFFFEA00),
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "Slide Guided Block",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.5.sp
                    )
                )
            }
        }
    }
}
