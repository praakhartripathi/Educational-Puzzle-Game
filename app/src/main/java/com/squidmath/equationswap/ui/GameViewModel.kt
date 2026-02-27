package com.squidmath.equationswap.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.squidmath.equationswap.abilities.AbilityManager
import com.squidmath.equationswap.abilities.AbilityState
import com.squidmath.equationswap.game.EquationValidator
import com.squidmath.equationswap.game.GridManager
import com.squidmath.equationswap.model.CellSymbol
import com.squidmath.equationswap.model.GameConfig
import com.squidmath.equationswap.model.Position
import com.squidmath.equationswap.model.display
import com.squidmath.equationswap.state.GameState
import com.squidmath.equationswap.state.GameStateController
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GameUiState(
    val grid: List<List<String>> = emptyList(),
    val rows: Int = 0,
    val cols: Int = 0,
    val selected: Position? = null,
    val helpSuggestion: Pair<Position, Position>? = null,
    val coins: Int = 0,
    val hearts: Int = 3,
    val timerSec: Int = 0,
    val combo: Int = 0,
    val equations: List<String> = emptyList(),
    val shadedRemaining: Int = 0,
    val freezeRemaining: Int = 0,
    val gameOver: Boolean = false,
    val win: Boolean = false
)

class GameViewModel : ViewModel() {
    private val gridManager = GridManager(EquationValidator())
    private val stateController = GameStateController(gridManager = gridManager)
    private val abilityManager = AbilityManager(gridManager)

    private val initialConfig = GameConfig(
        shadedCells = setOf(
            Position(3, 3), Position(3, 4),
            Position(4, 3), Position(4, 4)
        )
    )

    private val gameState = MutableStateFlow(stateController.start(initialConfig))
    private val abilityState = MutableStateFlow(AbilityState())
    private val selectedCell = MutableStateFlow<Position?>(null)
    private val helpSuggestion = MutableStateFlow<Pair<Position, Position>?>(null)

    private val _ui = MutableStateFlow(render())
    val ui: StateFlow<GameUiState> = _ui

    init {
        startTicker()
    }

    fun onCellTap(row: Int, col: Int) {
        val current = gameState.value
        if (current.isWin || current.isLose) return
        val tapped = Position(row, col)
        val selected = selectedCell.value
        if (selected == null) {
            selectedCell.value = tapped
            refreshUi()
            return
        }

        if (selected == tapped) {
            selectedCell.value = null
            refreshUi()
            return
        }

        val (next, _) = stateController.performSwap(current, selected, tapped)
        gameState.value = next
        selectedCell.value = null
        helpSuggestion.value = null
        refreshUi()
    }

    fun onUseHelp() {
        val grid = gameState.value.grid.map { it.toMutableList() }.toMutableList()
        val (nextAbility, suggestion) = abilityManager.useHelp(grid, abilityState.value)
        abilityState.value = nextAbility
        helpSuggestion.value = suggestion?.let { it.from to it.to }
        refreshUi()
    }

    fun onUseFreeze() {
        abilityState.value = abilityManager.useFreeze(abilityState.value)
        refreshUi()
    }

    private fun startTicker() {
        viewModelScope.launch {
            while (true) {
                delay(1_000)
                abilityState.update { abilityManager.tick(it) }
                gameState.update { stateController.tickTimer(it, abilityManager.timerIsFrozen(abilityState.value)) }
                refreshUi()
            }
        }
    }

    private fun refreshUi() {
        _ui.value = render()
    }

    private fun render(): GameUiState {
        val state: GameState = gameState.value
        val ability = abilityState.value
        return GameUiState(
            grid = state.grid.map { row -> row.map { it.display() } },
            rows = state.config.rows,
            cols = state.config.cols,
            selected = selectedCell.value,
            helpSuggestion = helpSuggestion.value,
            coins = state.coins,
            hearts = state.hearts,
            timerSec = state.timeRemainingSec,
            combo = state.comboCounter,
            equations = state.lastEquations,
            shadedRemaining = state.shadedRemaining.size,
            freezeRemaining = ability.freezeActiveSecRemaining,
            gameOver = state.isLose,
            win = state.isWin
        )
    }
}
