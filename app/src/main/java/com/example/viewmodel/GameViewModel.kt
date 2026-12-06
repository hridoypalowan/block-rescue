package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.LevelRepository
import com.example.model.Direction
import com.example.model.GridPos
import com.example.model.GridTile
import com.example.model.HandPointerDemo
import com.example.model.LevelConfig
import com.example.model.PowerUpSlot
import com.example.model.PowerUpType
import com.example.model.TileType
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GameUiState(
    val levelConfig: LevelConfig,
    val tiles: List<GridTile>,
    val movesUsed: Int,
    val maxMoves: Int,
    val starsFilled: Int,
    val powerUps: List<PowerUpSlot>,
    val selectedPowerUp: PowerUpType? = null,
    val selectedTilePos: GridPos? = null,
    val showHandPointer: Boolean = true,
    val activeHandDemo: HandPointerDemo,
    val isPathComplete: Boolean = false,
    val winningPath: List<GridPos> = emptyList(),
    val puppyWalkPos: GridPos = GridPos(0, 0),
    val isPuppyWalking: Boolean = false,
    val showVictoryModal: Boolean = false,
    val showLevelSelectModal: Boolean = false,
    val statusBannerText: String = "Drag or tap blocks to connect Barnaby's path to the doghouse!",
    val completedLevels: Set<Int> = setOf(41)
)

class GameViewModel : ViewModel() {

    private var walkJob: Job? = null

    private val initialLevel = LevelRepository.getLevel(42)

    private val _uiState = MutableStateFlow(
        buildInitialStateForLevel(
            level = initialLevel,
            preserveMidGameMoves = true,
            completedLevels = setOf(41)
        )
    )
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private fun buildInitialStateForLevel(
        level: LevelConfig,
        preserveMidGameMoves: Boolean,
        completedLevels: Set<Int>
    ): GameUiState {
        val computedTiles = recomputeConnectivityAndArrows(level.initialTiles, level.gridSize).first
        val moves = if (preserveMidGameMoves) level.initialMovesUsed else 0
        val stars = if (preserveMidGameMoves && level.levelNumber == 42) {
            2 // Matches "2 out of 3 stars filled" and "MOVES: 5 / 12" on Level 42!
        } else {
            calculateStars(moves, level)
        }
        return GameUiState(
            levelConfig = level,
            tiles = computedTiles,
            movesUsed = moves,
            maxMoves = level.maxMoves,
            starsFilled = stars,
            powerUps = level.initialPowerUps,
            selectedPowerUp = null,
            selectedTilePos = GridPos(level.handDemo.fromPos.row, level.handDemo.fromPos.col),
            showHandPointer = true,
            activeHandDemo = level.handDemo,
            isPathComplete = false,
            winningPath = emptyList(),
            puppyWalkPos = GridPos(0, 0),
            isPuppyWalking = false,
            showVictoryModal = false,
            showLevelSelectModal = false,
            statusBannerText = level.subtitle,
            completedLevels = completedLevels
        )
    }

    fun selectLevel(levelNumber: Int) {
        walkJob?.cancel()
        val level = LevelRepository.getLevel(levelNumber)
        _uiState.update { current ->
            buildInitialStateForLevel(
                level = level,
                preserveMidGameMoves = (levelNumber == 42),
                completedLevels = current.completedLevels
            )
        }
    }

    fun retryCurrentLevel() {
        walkJob?.cancel()
        _uiState.update { current ->
            buildInitialStateForLevel(
                level = current.levelConfig,
                preserveMidGameMoves = (current.levelConfig.levelNumber == 42),
                completedLevels = current.completedLevels
            )
        }
    }

    fun triggerHint() {
        _uiState.update { current ->
            val updatedTiles = current.tiles.map { tile ->
                tile.copy(isHintHighlighted = (tile.pos == current.activeHandDemo.fromPos || tile.pos == current.activeHandDemo.toPos))
            }
            current.copy(
                tiles = updatedTiles,
                showHandPointer = true,
                selectedTilePos = current.activeHandDemo.fromPos,
                statusBannerText = "HINT: ${current.activeHandDemo.label}"
            )
        }
    }

    fun toggleHandPointerOverlay() {
        _uiState.update { current ->
            current.copy(
                showHandPointer = !current.showHandPointer,
                statusBannerText = if (!current.showHandPointer) {
                    "Action Guide Hand enabled: ${current.activeHandDemo.label}"
                } else {
                    "Guide Hand hidden — freely slide & rotate blocks!"
                }
            )
        }
    }

    fun toggleLevelSelectModal(show: Boolean) {
        _uiState.update { it.copy(showLevelSelectModal = show) }
    }

    fun dismissVictoryModal() {
        _uiState.update { it.copy(showVictoryModal = false) }
    }

    fun nextLevel() {
        val currentNum = _uiState.value.levelConfig.levelNumber
        val nextNum = if (currentNum < 45) currentNum + 1 else 41
        selectLevel(nextNum)
    }

    fun selectPowerUp(type: PowerUpType) {
        _uiState.update { current ->
            val slot = current.powerUps.find { it.type == type }
            if (slot == null || slot.count <= 0) {
                return@update current.copy(
                    statusBannerText = "No ${type.title} power-ups remaining!"
                )
            }
            val newSelected = if (current.selectedPowerUp == type) null else type
            current.copy(
                selectedPowerUp = newSelected,
                statusBannerText = newSelected?.actionHint
                    ?: "Power-up canceled. Slide or tap blocks to build a path!"
            )
        }
    }

    fun onTileTapped(pos: GridPos) {
        val state = _uiState.value
        if (state.isPuppyWalking) return

        val tappedTile = state.tiles.find { it.row == pos.row && it.col == pos.col } ?: return

        // 1. Check if a Power-Up is currently armed
        val activePowerUp = state.selectedPowerUp
        if (activePowerUp != null) {
            applyPowerUpOnTile(activePowerUp, tappedTile)
            return
        }

        // 2. If user tapped an empty grass slot and there is an adjacent selected movable tile (or demo tile), slide it in!
        if (tappedTile.type == TileType.GRASS_EMPTY) {
            val candidateFrom = state.selectedTilePos?.takeIf { it.isAdjacentTo(pos) }
                ?: state.activeHandDemo.fromPos.takeIf { pos == state.activeHandDemo.toPos }

            if (candidateFrom != null) {
                val sourceTile = state.tiles.find { it.pos == candidateFrom }
                if (sourceTile != null && sourceTile.isMovable) {
                    slideTile(candidateFrom, pos)
                    return
                }
            }
            _uiState.update {
                it.copy(statusBannerText = "Empty Grass Slot — drag an adjacent block here or use Path Block!")
            }
            return
        }

        // 3. If user tapped a movable/rotatable block:
        // Select it and if it's already selected (or rotatable), rotate it 90 degrees clockwise!
        // Special UX convenience: if this tile is the active hand-demo source and the adjacent target is empty grass,
        // tapping the target grass slides it, whereas tapping the tile itself selects/rotates it!
        if (tappedTile.isRotatable) {
            val updatedRawTiles = state.tiles.map { tile ->
                if (tile.pos == pos) {
                    tile.copy(
                        rotationQuarterTurns = (tile.rotationQuarterTurns + 1) % 4,
                        isHintHighlighted = false
                    )
                } else {
                    tile
                }
            }
            commitBoardUpdate(
                rawTiles = updatedRawTiles,
                newSelectedPos = pos,
                moveCost = 1,
                actionDescription = "Rotated ${tappedTile.type.displayName} 90°! (Drag to slide into empty grass)"
            )
        } else if (tappedTile.isMovable) {
            _uiState.update {
                it.copy(
                    selectedTilePos = pos,
                    statusBannerText = "Selected ${tappedTile.type.displayName} — tap adjacent Grass or drag to slide!"
                )
            }
        } else if (tappedTile.type.isObstacle) {
            val neededTool = when (tappedTile.type) {
                TileType.WATER_HAZARD -> "Bridge"
                TileType.SPIKED_BUSH -> "Hammer"
                TileType.LOCKED_GATE -> "Gate Key or Hammer"
                TileType.STONE_BLOCK -> "Hammer"
                else -> "Power-Up"
            }
            _uiState.update {
                it.copy(
                    selectedTilePos = pos,
                    statusBannerText = "${tappedTile.type.displayName} blocks the way! Use $neededTool from the bottom tray."
                )
            }
        }
    }

    fun slideTile(fromPos: GridPos, toPos: GridPos) {
        val state = _uiState.value
        if (state.isPuppyWalking) return
        if (!fromPos.isAdjacentTo(toPos)) return

        val fromTile = state.tiles.find { it.pos == fromPos } ?: return
        val toTile = state.tiles.find { it.pos == toPos } ?: return

        if (!fromTile.isMovable) {
            _uiState.update {
                it.copy(statusBannerText = "${fromTile.type.displayName} is anchored in place!")
            }
            return
        }

        // Can slide into GRASS_EMPTY or swap with another movable path block
        if (toTile.type != TileType.GRASS_EMPTY && !toTile.isMovable) {
            _uiState.update {
                it.copy(statusBannerText = "Blocked by ${toTile.type.displayName}! Slide into an empty Grass space.")
            }
            return
        }

        val swappedTiles = state.tiles.map { tile ->
            when (tile.pos) {
                fromPos -> toTile.copy(
                    row = fromPos.row,
                    col = fromPos.col,
                    isHintHighlighted = false
                )
                toPos -> fromTile.copy(
                    row = toPos.row,
                    col = toPos.col,
                    isHintHighlighted = false
                )
                else -> tile.copy(isHintHighlighted = false)
            }
        }

        commitBoardUpdate(
            rawTiles = swappedTiles,
            newSelectedPos = toPos,
            moveCost = 1,
            actionDescription = "Slid ${fromTile.type.displayName} to (${toPos.row + 1}, ${toPos.col + 1})!",
            hideDemoHand = true
        )
    }

    private fun applyPowerUpOnTile(powerUp: PowerUpType, targetTile: GridTile) {
        val state = _uiState.value
        val pos = targetTile.pos

        val transformedTile: GridTile? = when (powerUp) {
            PowerUpType.HAMMER -> {
                if (targetTile.type in setOf(TileType.SPIKED_BUSH, TileType.STONE_BLOCK, TileType.LOCKED_GATE)) {
                    targetTile.copy(
                        type = TileType.DIRT_CROSS,
                        rotationQuarterTurns = 0,
                        isMovable = true,
                        isRotatable = false,
                        isHintHighlighted = false
                    )
                } else null
            }
            PowerUpType.BRIDGE -> {
                if (targetTile.type == TileType.WATER_HAZARD) {
                    targetTile.copy(
                        type = TileType.WOOD_BRIDGE, // 4-way wooden bridge / path crossing over water
                        rotationQuarterTurns = 0,
                        isMovable = false,
                        isRotatable = true,
                        isHintHighlighted = false
                    )
                } else null
            }
            PowerUpType.KEY -> {
                if (targetTile.type == TileType.LOCKED_GATE) {
                    targetTile.copy(
                        type = TileType.DIRT_CROSS,
                        rotationQuarterTurns = 0,
                        isMovable = true,
                        isRotatable = false,
                        isHintHighlighted = false
                    )
                } else null
            }
            PowerUpType.EXTRA_PATH -> {
                if (targetTile.type == TileType.GRASS_EMPTY) {
                    targetTile.copy(
                        type = TileType.DIRT_CROSS,
                        rotationQuarterTurns = 0,
                        isMovable = true,
                        isRotatable = false,
                        isHintHighlighted = false
                    )
                } else null
            }
        }

        if (transformedTile == null) {
            val expectedTarget = when (powerUp) {
                PowerUpType.HAMMER -> "a Spiked Bush, Stone Block, or Locked Gate"
                PowerUpType.BRIDGE -> "a Water Hazard tile"
                PowerUpType.KEY -> "a Locked Gate tile"
                PowerUpType.EXTRA_PATH -> "an empty Grass tile"
            }
            _uiState.update {
                it.copy(statusBannerText = "Use ${powerUp.title} on $expectedTarget!")
            }
            return
        }

        val updatedPowerUps = state.powerUps.map { slot ->
            if (slot.type == powerUp) slot.copy(count = (slot.count - 1).coerceAtLeast(0)) else slot
        }
        val updatedRawTiles = state.tiles.map { if (it.pos == pos) transformedTile else it }

        _uiState.update { it.copy(powerUps = updatedPowerUps, selectedPowerUp = null) }

        commitBoardUpdate(
            rawTiles = updatedRawTiles,
            newSelectedPos = pos,
            moveCost = 1,
            actionDescription = "Used ${powerUp.title} at (${pos.row + 1}, ${pos.col + 1})!",
            hideDemoHand = true
        )
    }

    private fun commitBoardUpdate(
        rawTiles: List<GridTile>,
        newSelectedPos: GridPos,
        moveCost: Int,
        actionDescription: String,
        hideDemoHand: Boolean = false
    ) {
        val state = _uiState.value
        val (computedTiles, winningPath) = recomputeConnectivityAndArrows(rawTiles, state.levelConfig.gridSize)
        val newMoves = state.movesUsed + moveCost
        val newStars = calculateStars(newMoves, state.levelConfig)
        val pathSolved = winningPath.isNotEmpty()

        _uiState.update { current ->
            current.copy(
                tiles = computedTiles,
                movesUsed = newMoves,
                starsFilled = newStars,
                selectedTilePos = newSelectedPos,
                showHandPointer = if (hideDemoHand || pathSolved) false else current.showHandPointer,
                isPathComplete = pathSolved,
                winningPath = winningPath,
                statusBannerText = if (pathSolved) {
                    "PATH CONNECTED! Watch Barnaby trot home to his Red Doghouse!"
                } else {
                    actionDescription
                }
            )
        }

        if (pathSolved) {
            startPuppyRescueWalk(winningPath)
        }
    }

    fun triggerPuppyWalkNow() {
        val state = _uiState.value
        if (state.winningPath.isNotEmpty() && !state.isPuppyWalking) {
            startPuppyRescueWalk(state.winningPath)
        }
    }

    private fun startPuppyRescueWalk(path: List<GridPos>) {
        walkJob?.cancel()
        walkJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isPuppyWalking = true,
                    puppyWalkPos = path.firstOrNull() ?: GridPos(0, 0)
                )
            }
            for (stepPos in path) {
                delay(260L)
                _uiState.update { it.copy(puppyWalkPos = stepPos) }
            }
            delay(350L)
            _uiState.update { current ->
                current.copy(
                    isPuppyWalking = false,
                    showVictoryModal = true,
                    completedLevels = current.completedLevels + current.levelConfig.levelNumber
                )
            }
        }
    }

    private fun calculateStars(movesUsed: Int, config: LevelConfig): Int {
        return when {
            movesUsed <= config.threeStarMaxMoves -> 3
            movesUsed <= config.twoStarMaxMoves -> 2
            else -> 1
        }
    }

    /**
     * Computes:
     * 1. Dynamic slide arrow indicators pointing toward adjacent GRASS_EMPTY tiles.
     * 2. BFS connectivity from (0,0) PUPPY_START to all reachable tiles and checks if (4,4) DOGHOUSE_GOAL is reached.
     */
    private fun recomputeConnectivityAndArrows(
        tiles: List<GridTile>,
        gridSize: Int
    ): Pair<List<GridTile>, List<GridPos>> {
        val tileMap = tiles.associateBy { it.pos }
        val startPos = tiles.find { it.type == TileType.PUPPY_START }?.pos ?: GridPos(0, 0)
        val goalPos = tiles.find { it.type == TileType.DOGHOUSE_GOAL }?.pos ?: GridPos(gridSize - 1, gridSize - 1)

        val visited = mutableSetOf<GridPos>()
        val parentMap = mutableMapOf<GridPos, GridPos>()
        val queue = ArrayDeque<GridPos>()

        if (tileMap[startPos]?.isPathTile() == true) {
            visited.add(startPos)
            queue.addLast(startPos)
        }

        while (queue.isNotEmpty()) {
            val currentPos = queue.removeFirst()
            val currentTile = tileMap[currentPos] ?: continue
            val currentOpenings = currentTile.activeOpenings()

            for (dir in currentOpenings) {
                val neighborPos = GridPos(currentPos.row + dir.dRow, currentPos.col + dir.dCol)
                if (neighborPos.row !in 0 until gridSize || neighborPos.col !in 0 until gridSize) continue
                if (neighborPos in visited) continue

                val neighborTile = tileMap[neighborPos] ?: continue
                if (!neighborTile.isPathTile()) continue

                // Check reciprocal opening from neighbor back to current tile
                if (dir.opposite() in neighborTile.activeOpenings()) {
                    visited.add(neighborPos)
                    parentMap[neighborPos] = currentPos
                    queue.addLast(neighborPos)
                }
            }
        }

        val winningPath = mutableListOf<GridPos>()
        if (goalPos in visited) {
            var cursor: GridPos? = goalPos
            while (cursor != null) {
                winningPath.add(0, cursor)
                cursor = parentMap[cursor]
            }
        }
        val winningSet = winningPath.toSet()

        val updatedTiles = tiles.map { tile ->
            // Compute adjacent GRASS_EMPTY directions for movable blocks
            val dynamicArrows = if (tile.isMovable) {
                Direction.entries.filter { dir ->
                    val adjPos = GridPos(tile.row + dir.dRow, tile.col + dir.dCol)
                    tileMap[adjPos]?.type == TileType.GRASS_EMPTY
                }
            } else {
                emptyList()
            }

            tile.copy(
                slideArrows = if (dynamicArrows.isNotEmpty()) dynamicArrows else tile.slideArrows,
                isConnectedToPuppy = tile.pos in visited,
                isOnWinningPath = tile.pos in winningSet
            )
        }

        return updatedTiles to winningPath
    }
}
