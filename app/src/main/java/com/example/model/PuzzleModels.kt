package com.example.model

enum class Direction(val dRow: Int, val dCol: Int) {
    NORTH(-1, 0),
    EAST(0, 1),
    SOUTH(1, 0),
    WEST(0, -1);

    fun opposite(): Direction = when (this) {
        NORTH -> SOUTH
        EAST -> WEST
        SOUTH -> NORTH
        WEST -> EAST
    }

    fun rotateClockwise(quarterTurns: Int): Direction {
        val normalized = ((quarterTurns % 4) + 4) % 4
        return entries[(ordinal + normalized) % 4]
    }
}

enum class TileType(
    val displayName: String,
    val baseOpenings: Set<Direction>,
    val isObstacle: Boolean = false
) {
    PUPPY_START(
        displayName = "Puppy Ledge",
        baseOpenings = setOf(Direction.EAST, Direction.SOUTH)
    ),
    DOGHOUSE_GOAL(
        displayName = "Red Doghouse",
        baseOpenings = setOf(Direction.NORTH, Direction.WEST)
    ),
    DIRT_STRAIGHT(
        displayName = "Dirt Path",
        baseOpenings = setOf(Direction.NORTH, Direction.SOUTH)
    ),
    DIRT_CORNER(
        displayName = "Corner Path",
        baseOpenings = setOf(Direction.NORTH, Direction.EAST)
    ),
    DIRT_TEE(
        displayName = "T-Junction Path",
        baseOpenings = setOf(Direction.NORTH, Direction.EAST, Direction.SOUTH)
    ),
    DIRT_CROSS(
        displayName = "Crossroads Path",
        baseOpenings = setOf(Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST)
    ),
    WOOD_BRIDGE(
        displayName = "Wood Bridge",
        baseOpenings = setOf(Direction.NORTH, Direction.SOUTH)
    ),
    GRASS_EMPTY(
        displayName = "Grass Slot",
        baseOpenings = emptySet()
    ),
    STONE_BLOCK(
        displayName = "Stone Block",
        baseOpenings = emptySet(),
        isObstacle = true
    ),
    WATER_HAZARD(
        displayName = "Water Hazard",
        baseOpenings = emptySet(),
        isObstacle = true
    ),
    SPIKED_BUSH(
        displayName = "Spiked Bush",
        baseOpenings = emptySet(),
        isObstacle = true
    ),
    LOCKED_GATE(
        displayName = "Locked Gate",
        baseOpenings = emptySet(),
        isObstacle = true
    )
}

data class GridPos(val row: Int, val col: Int) {
    fun isAdjacentTo(other: GridPos): Boolean {
        val dr = kotlin.math.abs(row - other.row)
        val dc = kotlin.math.abs(col - other.col)
        return (dr == 1 && dc == 0) || (dr == 0 && dc == 1)
    }
}

data class GridTile(
    val id: String,
    val row: Int,
    val col: Int,
    val type: TileType,
    val rotationQuarterTurns: Int = 0,
    val isMovable: Boolean = false,
    val isRotatable: Boolean = false,
    val slideArrows: List<Direction> = emptyList(),
    val isConnectedToPuppy: Boolean = false,
    val isOnWinningPath: Boolean = false,
    val isHintHighlighted: Boolean = false
) {
    val pos: GridPos get() = GridPos(row, col)

    fun activeOpenings(): Set<Direction> {
        return type.baseOpenings.map { it.rotateClockwise(rotationQuarterTurns) }.toSet()
    }

    fun isPathTile(): Boolean {
        return type in setOf(
            TileType.PUPPY_START,
            TileType.DOGHOUSE_GOAL,
            TileType.DIRT_STRAIGHT,
            TileType.DIRT_CORNER,
            TileType.DIRT_TEE,
            TileType.DIRT_CROSS,
            TileType.WOOD_BRIDGE
        )
    }
}

enum class PowerUpType(
    val title: String,
    val actionHint: String
) {
    HAMMER(
        title = "Hammer",
        actionHint = "Tap any Spiked Bush, Stone, or Gate to smash it into a pathway!"
    ),
    BRIDGE(
        title = "Bridge",
        actionHint = "Tap any Water Hazard tile to lay down a sturdy wooden bridge!"
    ),
    KEY(
        title = "Gate Key",
        actionHint = "Tap any Locked Gate to unlock it into an open dirt path!"
    ),
    EXTRA_PATH(
        title = "Path Block",
        actionHint = "Tap any empty Grass tile to place a 4-way Dirt Crossroads!"
    )
}

data class PowerUpSlot(
    val type: PowerUpType,
    val count: Int
)

data class HandPointerDemo(
    val fromPos: GridPos,
    val toPos: GridPos,
    val label: String
)

data class LevelConfig(
    val levelNumber: Int,
    val title: String,
    val subtitle: String,
    val gridSize: Int = 5,
    val initialMovesUsed: Int,
    val maxMoves: Int,
    val threeStarMaxMoves: Int,
    val twoStarMaxMoves: Int,
    val initialTiles: List<GridTile>,
    val initialPowerUps: List<PowerUpSlot>,
    val handDemo: HandPointerDemo
)
