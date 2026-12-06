package com.example.data

import com.example.model.Direction
import com.example.model.GridPos
import com.example.model.GridTile
import com.example.model.HandPointerDemo
import com.example.model.LevelConfig
import com.example.model.PowerUpSlot
import com.example.model.PowerUpType
import com.example.model.TileType

object LevelRepository {

    val levels: List<LevelConfig> by lazy {
        listOf(
            createLevel41(),
            createLevel42(),
            createLevel43(),
            createLevel44(),
            createLevel45()
        )
    }

    fun getLevel(levelNumber: Int): LevelConfig {
        return levels.find { it.levelNumber == levelNumber } ?: createLevel42()
    }

    /**
     * Featured Level 42: Matches the exact scene from the prompt:
     * - Level 42, MOVES: 5 / 12, 2 out of 3 stars filled
     * - Top-left (0,0): Trapped brown puppy on grassy ledge
     * - Bottom-right (4,4): Cozy red doghouse destination
     * - Obstacles: Water hazards, spiked bushes, locked gate, stone blocks
     * - Semi-transparent glowing hand pointer dragging block (1,3) down to (2,3) with dotted trail lines!
     */
    private fun createLevel42(): LevelConfig {
        val tiles = listOf(
            // Row 0
            GridTile("r0c0", 0, 0, TileType.PUPPY_START),
            GridTile(
                id = "r0c1", row = 0, col = 1,
                type = TileType.DIRT_STRAIGHT,
                rotationQuarterTurns = 1, // E-W
                isMovable = true,
                isRotatable = true,
                slideArrows = listOf(Direction.EAST)
            ),
            GridTile(
                id = "r0c2", row = 0, col = 2,
                type = TileType.DIRT_CORNER,
                rotationQuarterTurns = 2, // S-W
                isMovable = true,
                isRotatable = true,
                slideArrows = listOf(Direction.SOUTH)
            ),
            GridTile("r0c3", 0, 3, TileType.SPIKED_BUSH),
            GridTile("r0c4", 0, 4, TileType.STONE_BLOCK, isMovable = false),

            // Row 1
            GridTile("r1c0", 1, 0, TileType.WATER_HAZARD),
            GridTile("r1c1", 1, 1, TileType.STONE_BLOCK, isMovable = true, slideArrows = listOf(Direction.SOUTH)),
            GridTile(
                id = "r1c2", row = 1, col = 2,
                type = TileType.DIRT_STRAIGHT,
                rotationQuarterTurns = 0, // N-S
                isMovable = true,
                isRotatable = true,
                slideArrows = listOf(Direction.NORTH, Direction.SOUTH)
            ),
            // This block at (1,3) is being tapped & dragged down to (2,3) by the glowing hand pointer!
            GridTile(
                id = "r1c3", row = 1, col = 3,
                type = TileType.DIRT_CORNER,
                rotationQuarterTurns = 2, // S-W (connects West (2,2) to South (3,3) once slid to (2,3)!)
                isMovable = true,
                isRotatable = true,
                slideArrows = listOf(Direction.SOUTH, Direction.EAST),
                isHintHighlighted = true
            ),
            GridTile("r1c4", 1, 4, TileType.GRASS_EMPTY),

            // Row 2
            GridTile("r2c0", 2, 0, TileType.SPIKED_BUSH),
            GridTile("r2c1", 2, 1, TileType.WATER_HAZARD),
            GridTile(
                id = "r2c2", row = 2, col = 2,
                type = TileType.DIRT_CORNER,
                rotationQuarterTurns = 0, // N-E (connects North (1,2) to East (2,3)!)
                isMovable = true,
                isRotatable = true,
                slideArrows = listOf(Direction.EAST)
            ),
            GridTile("r2c3", 2, 3, TileType.GRASS_EMPTY), // Target of the glowing hand drag!
            GridTile("r2c4", 2, 4, TileType.LOCKED_GATE),

            // Row 3
            GridTile("r3c0", 3, 0, TileType.GRASS_EMPTY),
            GridTile(
                id = "r3c1", row = 3, col = 1,
                type = TileType.WOOD_BRIDGE,
                rotationQuarterTurns = 1, // E-W
                isMovable = true,
                isRotatable = true,
                slideArrows = listOf(Direction.WEST)
            ),
            GridTile("r3c2", 3, 2, TileType.WATER_HAZARD),
            GridTile(
                id = "r3c3", row = 3, col = 3,
                type = TileType.DIRT_CORNER,
                rotationQuarterTurns = 0, // N-E (connects North (2,3) to East (3,4)!)
                isMovable = true,
                isRotatable = true,
                slideArrows = listOf(Direction.NORTH, Direction.EAST)
            ),
            GridTile(
                id = "r3c4", row = 3, col = 4,
                type = TileType.DIRT_CORNER,
                rotationQuarterTurns = 2, // S-W (connects West (3,3) to South (4,4) Doghouse!)
                isMovable = true,
                isRotatable = true,
                slideArrows = listOf(Direction.SOUTH, Direction.WEST)
            ),

            // Row 4
            GridTile("r4c0", 4, 0, TileType.STONE_BLOCK),
            GridTile("r4c1", 4, 1, TileType.SPIKED_BUSH),
            GridTile(
                id = "r4c2", row = 4, col = 2,
                type = TileType.DIRT_STRAIGHT,
                rotationQuarterTurns = 1, // E-W
                isMovable = true,
                isRotatable = true,
                slideArrows = listOf(Direction.EAST)
            ),
            GridTile(
                id = "r4c3", row = 4, col = 3,
                type = TileType.DIRT_STRAIGHT,
                rotationQuarterTurns = 1, // E-W
                isMovable = true,
                isRotatable = true,
                slideArrows = listOf(Direction.EAST)
            ),
            GridTile("r4c4", 4, 4, TileType.DOGHOUSE_GOAL)
        )

        return LevelConfig(
            levelNumber = 42,
            title = "Riverside Brambles",
            subtitle = "Slide the corner dirt block into place or bridge the river!",
            gridSize = 5,
            initialMovesUsed = 5,
            maxMoves = 12,
            threeStarMaxMoves = 7,
            twoStarMaxMoves = 10,
            initialTiles = tiles,
            initialPowerUps = listOf(
                PowerUpSlot(PowerUpType.HAMMER, 2),
                PowerUpSlot(PowerUpType.BRIDGE, 1),
                PowerUpSlot(PowerUpType.KEY, 1),
                PowerUpSlot(PowerUpType.EXTRA_PATH, 2)
            ),
            handDemo = HandPointerDemo(
                fromPos = GridPos(1, 3),
                toPos = GridPos(2, 3),
                label = "Slide path block down to connect!"
            )
        )
    }

    private fun createLevel41(): LevelConfig {
        val tiles = listOf(
            GridTile("41_0_0", 0, 0, TileType.PUPPY_START),
            GridTile("41_0_1", 0, 1, TileType.DIRT_STRAIGHT, 1, isMovable = true, isRotatable = true, slideArrows = listOf(Direction.EAST)),
            GridTile("41_0_2", 0, 2, TileType.DIRT_CORNER, 2, isMovable = true, isRotatable = true, slideArrows = listOf(Direction.SOUTH)),
            GridTile("41_0_3", 0, 3, TileType.GRASS_EMPTY),
            GridTile("41_0_4", 0, 4, TileType.STONE_BLOCK),

            GridTile("41_1_0", 1, 0, TileType.SPIKED_BUSH),
            GridTile("41_1_1", 1, 1, TileType.WATER_HAZARD),
            GridTile("41_1_2", 1, 2, TileType.DIRT_STRAIGHT, 0, isMovable = true, isRotatable = true),
            GridTile("41_1_3", 1, 3, TileType.GRASS_EMPTY),
            GridTile("41_1_4", 1, 4, TileType.SPIKED_BUSH),

            GridTile("41_2_0", 2, 0, TileType.STONE_BLOCK),
            GridTile("41_2_1", 2, 1, TileType.DIRT_CORNER, 0, isMovable = true, isRotatable = true, slideArrows = listOf(Direction.EAST), isHintHighlighted = true),
            GridTile("41_2_2", 2, 2, TileType.GRASS_EMPTY),
            GridTile("41_2_3", 2, 3, TileType.DIRT_CORNER, 2, isMovable = true, isRotatable = true),
            GridTile("41_2_4", 2, 4, TileType.LOCKED_GATE),

            GridTile("41_3_0", 3, 0, TileType.GRASS_EMPTY),
            GridTile("41_3_1", 3, 1, TileType.WATER_HAZARD),
            GridTile("41_3_2", 3, 2, TileType.STONE_BLOCK),
            GridTile("41_3_3", 3, 3, TileType.DIRT_STRAIGHT, 0, isMovable = true, isRotatable = true),
            GridTile("41_3_4", 3, 4, TileType.GRASS_EMPTY),

            GridTile("41_4_0", 4, 0, TileType.STONE_BLOCK),
            GridTile("41_4_1", 4, 1, TileType.SPIKED_BUSH),
            GridTile("41_4_2", 4, 2, TileType.GRASS_EMPTY),
            GridTile("41_4_3", 4, 3, TileType.DIRT_CORNER, 0, isMovable = true, isRotatable = true, slideArrows = listOf(Direction.EAST)),
            GridTile("41_4_4", 4, 4, TileType.DOGHOUSE_GOAL)
        )
        return LevelConfig(
            levelNumber = 41,
            title = "Meadow Crossing",
            subtitle = "Slide the left corner into the center gap!",
            initialMovesUsed = 2,
            maxMoves = 10,
            threeStarMaxMoves = 5,
            twoStarMaxMoves = 8,
            initialTiles = tiles,
            initialPowerUps = listOf(
                PowerUpSlot(PowerUpType.HAMMER, 2),
                PowerUpSlot(PowerUpType.BRIDGE, 2),
                PowerUpSlot(PowerUpType.KEY, 1),
                PowerUpSlot(PowerUpType.EXTRA_PATH, 1)
            ),
            handDemo = HandPointerDemo(GridPos(2, 1), GridPos(2, 2), "Slide corner right!")
        )
    }

    private fun createLevel43(): LevelConfig {
        val tiles = listOf(
            GridTile("43_0_0", 0, 0, TileType.PUPPY_START),
            GridTile("43_0_1", 0, 1, TileType.GRASS_EMPTY),
            GridTile("43_0_2", 0, 2, TileType.WATER_HAZARD),
            GridTile("43_0_3", 0, 3, TileType.SPIKED_BUSH),
            GridTile("43_0_4", 0, 4, TileType.STONE_BLOCK),

            GridTile("43_1_0", 1, 0, TileType.DIRT_STRAIGHT, 0, isMovable = true, isRotatable = true, slideArrows = listOf(Direction.SOUTH)),
            GridTile("43_1_1", 1, 1, TileType.STONE_BLOCK),
            GridTile("43_1_2", 1, 2, TileType.WOOD_BRIDGE, 1, isMovable = true, isRotatable = true),
            GridTile("43_1_3", 1, 3, TileType.GRASS_EMPTY),
            GridTile("43_1_4", 1, 4, TileType.STONE_BLOCK),

            GridTile("43_2_0", 2, 0, TileType.DIRT_CORNER, 0, isMovable = true, isRotatable = true, slideArrows = listOf(Direction.EAST)),
            GridTile("43_2_1", 2, 1, TileType.DIRT_STRAIGHT, 1, isMovable = true, isRotatable = true),
            GridTile("43_2_2", 2, 2, TileType.WATER_HAZARD),
            GridTile("43_2_3", 2, 3, TileType.DIRT_CORNER, 2, isMovable = true, isRotatable = true),
            GridTile("43_2_4", 2, 4, TileType.GRASS_EMPTY),

            GridTile("43_3_0", 3, 0, TileType.SPIKED_BUSH),
            GridTile("43_3_1", 3, 1, TileType.GRASS_EMPTY),
            GridTile("43_3_2", 3, 2, TileType.WATER_HAZARD),
            GridTile("43_3_3", 3, 3, TileType.LOCKED_GATE),
            GridTile("43_3_4", 3, 4, TileType.DIRT_STRAIGHT, 0, isMovable = true, isRotatable = true),

            GridTile("43_4_0", 4, 0, TileType.STONE_BLOCK),
            GridTile("43_4_1", 4, 1, TileType.GRASS_EMPTY),
            GridTile("43_4_2", 4, 2, TileType.SPIKED_BUSH),
            GridTile("43_4_3", 4, 3, TileType.DIRT_CORNER, 0, isMovable = true, isRotatable = true),
            GridTile("43_4_4", 4, 4, TileType.DOGHOUSE_GOAL)
        )
        return LevelConfig(
            levelNumber = 43,
            title = "Creek & Iron Gate",
            subtitle = "Use a Bridge over the creek and a Key on the Locked Gate!",
            initialMovesUsed = 3,
            maxMoves = 12,
            threeStarMaxMoves = 7,
            twoStarMaxMoves = 10,
            initialTiles = tiles,
            initialPowerUps = listOf(
                PowerUpSlot(PowerUpType.HAMMER, 2),
                PowerUpSlot(PowerUpType.BRIDGE, 2),
                PowerUpSlot(PowerUpType.KEY, 2),
                PowerUpSlot(PowerUpType.EXTRA_PATH, 2)
            ),
            handDemo = HandPointerDemo(GridPos(1, 2), GridPos(1, 3), "Bridge the water & unlock the gate!")
        )
    }

    private fun createLevel44(): LevelConfig {
        val tiles = listOf(
            GridTile("44_0_0", 0, 0, TileType.PUPPY_START),
            GridTile("44_0_1", 0, 1, TileType.DIRT_STRAIGHT, 1, isMovable = true, isRotatable = true),
            GridTile("44_0_2", 0, 2, TileType.SPIKED_BUSH),
            GridTile("44_0_3", 0, 3, TileType.DIRT_CORNER, 2, isMovable = true, isRotatable = true),
            GridTile("44_0_4", 0, 4, TileType.GRASS_EMPTY),

            GridTile("44_1_0", 1, 0, TileType.STONE_BLOCK),
            GridTile("44_1_1", 1, 1, TileType.WATER_HAZARD),
            GridTile("44_1_2", 1, 2, TileType.DIRT_STRAIGHT, 1, isMovable = true, isRotatable = true, slideArrows = listOf(Direction.NORTH)),
            GridTile("44_1_3", 1, 3, TileType.DIRT_STRAIGHT, 0, isMovable = true, isRotatable = true),
            GridTile("44_1_4", 1, 4, TileType.SPIKED_BUSH),

            GridTile("44_2_0", 2, 0, TileType.GRASS_EMPTY),
            GridTile("44_2_1", 2, 1, TileType.WATER_HAZARD),
            GridTile("44_2_2", 2, 2, TileType.STONE_BLOCK),
            GridTile("44_2_3", 2, 3, TileType.DIRT_CORNER, 0, isMovable = true, isRotatable = true),
            GridTile("44_2_4", 2, 4, TileType.DIRT_CORNER, 2, isMovable = true, isRotatable = true),

            GridTile("44_3_0", 3, 0, TileType.SPIKED_BUSH),
            GridTile("44_3_1", 3, 1, TileType.LOCKED_GATE),
            GridTile("44_3_2", 3, 2, TileType.GRASS_EMPTY),
            GridTile("44_3_3", 3, 3, TileType.WATER_HAZARD),
            GridTile("44_3_4", 3, 4, TileType.DIRT_STRAIGHT, 0, isMovable = true, isRotatable = true),

            GridTile("44_4_0", 4, 0, TileType.STONE_BLOCK),
            GridTile("44_4_1", 4, 1, TileType.GRASS_EMPTY),
            GridTile("44_4_2", 4, 2, TileType.SPIKED_BUSH),
            GridTile("44_4_3", 4, 3, TileType.STONE_BLOCK),
            GridTile("44_4_4", 4, 4, TileType.DOGHOUSE_GOAL)
        )
        return LevelConfig(
            levelNumber = 44,
            title = "Thorn Thicket",
            subtitle = "Smash the spiked bush at the top with your Hammer!",
            initialMovesUsed = 4,
            maxMoves = 14,
            threeStarMaxMoves = 7,
            twoStarMaxMoves = 11,
            initialTiles = tiles,
            initialPowerUps = listOf(
                PowerUpSlot(PowerUpType.HAMMER, 3),
                PowerUpSlot(PowerUpType.BRIDGE, 1),
                PowerUpSlot(PowerUpType.KEY, 1),
                PowerUpSlot(PowerUpType.EXTRA_PATH, 2)
            ),
            handDemo = HandPointerDemo(GridPos(1, 2), GridPos(0, 2), "Smash bush at (0,2) with Hammer!")
        )
    }

    private fun createLevel45(): LevelConfig {
        val tiles = listOf(
            GridTile("45_0_0", 0, 0, TileType.PUPPY_START),
            GridTile("45_0_1", 0, 1, TileType.DIRT_CORNER, 2, isMovable = true, isRotatable = true),
            GridTile("45_0_2", 0, 2, TileType.WATER_HAZARD),
            GridTile("45_0_3", 0, 3, TileType.STONE_BLOCK),
            GridTile("45_0_4", 0, 4, TileType.SPIKED_BUSH),

            GridTile("45_1_0", 1, 0, TileType.GRASS_EMPTY),
            GridTile("45_1_1", 1, 1, TileType.DIRT_CORNER, 0, isMovable = true, isRotatable = true),
            GridTile("45_1_2", 1, 2, TileType.WOOD_BRIDGE, 1, isMovable = true, isRotatable = true),
            GridTile("45_1_3", 1, 3, TileType.DIRT_CORNER, 2, isMovable = true, isRotatable = true),
            GridTile("45_1_4", 1, 4, TileType.GRASS_EMPTY),

            GridTile("45_2_0", 2, 0, TileType.SPIKED_BUSH),
            GridTile("45_2_1", 2, 1, TileType.STONE_BLOCK),
            GridTile("45_2_2", 2, 2, TileType.WATER_HAZARD),
            GridTile("45_2_3", 2, 3, TileType.LOCKED_GATE),
            GridTile("45_2_4", 2, 4, TileType.STONE_BLOCK),

            GridTile("45_3_0", 3, 0, TileType.GRASS_EMPTY),
            GridTile("45_3_1", 3, 1, TileType.WATER_HAZARD),
            GridTile("45_3_2", 3, 2, TileType.GRASS_EMPTY),
            GridTile("45_3_3", 3, 3, TileType.DIRT_CORNER, 0, isMovable = true, isRotatable = true),
            GridTile("45_3_4", 3, 4, TileType.DIRT_CORNER, 2, isMovable = true, isRotatable = true),

            GridTile("45_4_0", 4, 0, TileType.STONE_BLOCK),
            GridTile("45_4_1", 4, 1, TileType.SPIKED_BUSH),
            GridTile("45_4_2", 4, 2, TileType.GRASS_EMPTY),
            GridTile("45_4_3", 4, 3, TileType.STONE_BLOCK),
            GridTile("45_4_4", 4, 4, TileType.DOGHOUSE_GOAL)
        )
        return LevelConfig(
            levelNumber = 45,
            title = "Fortress Canyon",
            subtitle = "Unlock the canyon gate to guide Barnaby home!",
            initialMovesUsed = 1,
            maxMoves = 12,
            threeStarMaxMoves = 5,
            twoStarMaxMoves = 9,
            initialTiles = tiles,
            initialPowerUps = listOf(
                PowerUpSlot(PowerUpType.HAMMER, 2),
                PowerUpSlot(PowerUpType.BRIDGE, 2),
                PowerUpSlot(PowerUpType.KEY, 2),
                PowerUpSlot(PowerUpType.EXTRA_PATH, 2)
            ),
            handDemo = HandPointerDemo(GridPos(1, 3), GridPos(2, 3), "Use Gate Key on (2,3)!")
        )
    }
}
