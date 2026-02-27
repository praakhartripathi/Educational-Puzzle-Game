package com.squidmath.equationswap.state

import com.squidmath.equationswap.game.EquationValidator
import com.squidmath.equationswap.game.GridManager
import com.squidmath.equationswap.model.CellSymbol
import com.squidmath.equationswap.model.GameConfig
import com.squidmath.equationswap.model.Position

class GameStateController(
    private val gridManager: GridManager = GridManager(),
    private val validator: EquationValidator = EquationValidator()
) {
    fun start(config: GameConfig): GameState {
        val grid = gridManager.generate(config.rows, config.cols, config.difficulty)
        return GameState(
            config = config,
            grid = grid,
            shadedRemaining = config.shadedCells,
            coins = 0,
            hearts = config.startHearts,
            timeRemainingSec = config.difficulty.timeLimitSec
        )
    }

    fun performSwap(state: GameState, a: Position, b: Position): Pair<GameState, MoveResult> {
        if (!gridManager.areAdjacent(a, b)) {
            return state to MoveResult(false, 0, emptyList(), 0, 0)
        }

        val mutableGrid = state.grid.map { it.toMutableList() }.toMutableList()
        gridManager.swap(mutableGrid, a, b)

        var matches = validator.findMatches(mutableGrid)
        if (matches.isEmpty()) {
            gridManager.swap(mutableGrid, a, b)
            return state.copy(grid = mutableGrid, phase = EnginePhase.IDLE) to MoveResult(false, 0, emptyList(), 0, 0)
        }

        var coinsGained = 0
        var comboStep = 0
        var totalPopped = 0
        val equations = mutableListOf<String>()
        var shadedRemaining = state.shadedRemaining.toMutableSet()
        var currentGrid: MutableList<MutableList<CellSymbol>> = mutableGrid

        while (matches.isNotEmpty()) {
            comboStep += 1
            val popPositions = matches.flatMap { it.positions }.toSet()
            totalPopped += popPositions.size

            matches.forEach { match ->
                equations.add(match.text)
                val comboBonus = comboStep - 1
                coinsGained += match.coinReward + comboBonus
            }

            shadedRemaining.removeAll(popPositions)

            val nullableGrid = currentGrid.map { it.toMutableList<CellSymbol?>() }.toMutableList()
            popPositions.forEach { pos ->
                nullableGrid[pos.row][pos.col] = null
            }

            currentGrid = gridManager.applyGravityAndRefill(nullableGrid, state.config.difficulty)
            matches = validator.findMatches(currentGrid)
        }

        val newState = state.copy(
            grid = currentGrid,
            shadedRemaining = shadedRemaining,
            coins = state.coins + coinsGained,
            comboCounter = comboStep,
            phase = EnginePhase.IDLE,
            lastEquations = equations
        )

        return newState to MoveResult(
            accepted = true,
            poppedCount = totalPopped,
            equations = equations,
            comboChains = comboStep,
            coinGain = coinsGained
        )
    }

    fun tickTimer(state: GameState, frozen: Boolean): GameState {
        if (frozen || state.isWin || state.isLose) return state
        val nextTime = (state.timeRemainingSec - 1).coerceAtLeast(0)
        if (nextTime > 0) return state.copy(timeRemainingSec = nextTime)

        val nextHearts = (state.hearts - 1).coerceAtLeast(0)
        return if (nextHearts <= 0) {
            state.copy(timeRemainingSec = 0, hearts = 0)
        } else {
            val restarted = start(state.config)
            restarted.copy(hearts = nextHearts, coins = state.coins)
        }
    }
}
