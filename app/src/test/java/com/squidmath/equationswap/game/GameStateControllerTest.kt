package com.squidmath.equationswap.game

import com.squidmath.equationswap.model.CellSymbol
import com.squidmath.equationswap.model.Difficulty
import com.squidmath.equationswap.model.GameConfig
import com.squidmath.equationswap.model.OperatorSymbol
import com.squidmath.equationswap.model.Position
import com.squidmath.equationswap.state.EnginePhase
import com.squidmath.equationswap.state.GameState
import com.squidmath.equationswap.state.GameStateController
import kotlin.random.Random
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GameStateControllerTest {
    private val gridManager = GridManager(EquationValidator(), Random(42))
    private val controller = GameStateController(gridManager, EquationValidator())

    @Test
    fun invalidSwapReverts() {
        val config = GameConfig(rows = 1, cols = 3, difficulty = Difficulty.EASY)
        val state = GameState(
            config = config,
            grid = listOf(listOf(CellSymbol.Number(1), CellSymbol.Number(2), CellSymbol.Number(3))),
            shadedRemaining = emptySet(),
            phase = EnginePhase.IDLE
        )

        val (next, result) = controller.performSwap(state, Position(0, 0), Position(0, 1))

        assertFalse(result.accepted)
        assertTrue(next.grid == state.grid)
    }

    @Test
    fun validSwapPopsAndRewardsCoins() {
        val config = GameConfig(rows = 1, cols = 5, difficulty = Difficulty.EASY)
        val state = GameState(
            config = config,
            grid = listOf(
                listOf(
                    CellSymbol.Number(2),
                    CellSymbol.Operator(OperatorSymbol.ADD),
                    CellSymbol.Number(5),
                    CellSymbol.Equals,
                    CellSymbol.Number(3)
                )
            ),
            shadedRemaining = setOf(Position(0, 0), Position(0, 1), Position(0, 2), Position(0, 3), Position(0, 4)),
            phase = EnginePhase.IDLE
        )

        val (next, result) = controller.performSwap(state, Position(0, 2), Position(0, 4))

        assertTrue(result.accepted)
        assertTrue(result.coinGain >= 2)
        assertTrue(next.coins >= 2)
        assertTrue(next.shadedRemaining.size < state.shadedRemaining.size)
    }
}
