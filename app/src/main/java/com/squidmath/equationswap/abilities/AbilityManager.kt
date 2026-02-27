package com.squidmath.equationswap.abilities

import com.squidmath.equationswap.game.GridManager
import com.squidmath.equationswap.model.CellSymbol
import com.squidmath.equationswap.model.MoveSuggestion

data class AbilityState(
    val freezeDurationSec: Int = 10,
    val freezeUses: Int = 1,
    val helpUses: Int = 3,
    val freezeActiveSecRemaining: Int = 0
)

class AbilityManager(
    private val gridManager: GridManager
) {
    fun useHelp(grid: MutableList<MutableList<CellSymbol>>, state: AbilityState): Pair<AbilityState, MoveSuggestion?> {
        if (state.helpUses <= 0) return state to null
        val move = gridManager.findAnyValidSwap(grid)
        return state.copy(helpUses = state.helpUses - 1) to move
    }

    fun useFreeze(state: AbilityState): AbilityState {
        if (state.freezeUses <= 0 || state.freezeActiveSecRemaining > 0) return state
        return state.copy(
            freezeUses = state.freezeUses - 1,
            freezeActiveSecRemaining = state.freezeDurationSec
        )
    }

    fun tick(state: AbilityState): AbilityState {
        if (state.freezeActiveSecRemaining <= 0) return state
        return state.copy(freezeActiveSecRemaining = state.freezeActiveSecRemaining - 1)
    }

    fun timerIsFrozen(state: AbilityState): Boolean = state.freezeActiveSecRemaining > 0
}
