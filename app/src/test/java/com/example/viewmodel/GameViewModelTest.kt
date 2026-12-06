package com.example.viewmodel

import com.example.model.GridPos
import com.example.model.PowerUpType
import com.example.model.TileType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class GameViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var viewModel: GameViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        viewModel = GameViewModel()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state starts on Level 42 with correct defaults`() {
        val state = viewModel.uiState.value
        assertEquals(42, state.levelConfig.levelNumber)
        assertEquals(5, state.movesUsed)
        assertEquals(2, state.starsFilled)
        assertEquals(GridPos(1, 3), state.activeHandDemo.fromPos)
        assertEquals(GridPos(2, 3), state.activeHandDemo.toPos)
        assertFalse(state.isPathComplete)
        assertFalse(state.showVictoryModal)
    }

    @Test
    fun `sliding guided corner block solves Level 42`() {
        // Slide tile from (1,3) to (2,3)
        viewModel.slideTile(GridPos(1, 3), GridPos(2, 3))

        val state = viewModel.uiState.value
        assertEquals(6, state.movesUsed)
        assertTrue(state.isPathComplete)
        assertTrue(state.winningPath.isNotEmpty())
        assertEquals(GridPos(0, 0), state.winningPath.first())
        assertEquals(GridPos(4, 4), state.winningPath.last())
    }

    @Test
    fun `selecting level updates configuration`() {
        viewModel.selectLevel(41)
        var state = viewModel.uiState.value
        assertEquals(41, state.levelConfig.levelNumber)

        viewModel.selectLevel(43)
        state = viewModel.uiState.value
        assertEquals(43, state.levelConfig.levelNumber)
    }

    @Test
    fun `selecting powerup arms and disarms powerup`() {
        viewModel.selectPowerUp(PowerUpType.HAMMER)
        assertEquals(PowerUpType.HAMMER, viewModel.uiState.value.selectedPowerUp)

        // Toggle again to disarm
        viewModel.selectPowerUp(PowerUpType.HAMMER)
        assertNull(viewModel.uiState.value.selectedPowerUp)
    }

    @Test
    fun `applying bridge powerup on water hazard converts it to wood bridge`() {
        viewModel.selectPowerUp(PowerUpType.BRIDGE)
        viewModel.onTileTapped(GridPos(1, 0)) // Water hazard in Level 42

        val state = viewModel.uiState.value
        val tile = state.tiles.find { it.pos == GridPos(1, 0) }
        assertNotNull(tile)
        assertEquals(TileType.WOOD_BRIDGE, tile!!.type)
        assertNull(state.selectedPowerUp)
    }

    @Test
    fun `retry level resets board state`() {
        viewModel.slideTile(GridPos(1, 3), GridPos(2, 3))
        viewModel.retryCurrentLevel()

        val state = viewModel.uiState.value
        assertEquals(5, state.movesUsed)
        assertFalse(state.isPathComplete)
    }

    @Test
    fun `trigger hint highlights hand demo blocks`() {
        viewModel.triggerHint()
        val state = viewModel.uiState.value
        assertTrue(state.showHandPointer)
        assertTrue(state.statusBannerText.contains("HINT:"))
    }
}
