package com.squidmath.equationswap.state

import com.squidmath.equationswap.model.CellSymbol
import com.squidmath.equationswap.model.GameConfig
import com.squidmath.equationswap.model.Position

enum class EnginePhase {
    IDLE,
    SWAP,
    VALIDATE,
    POP,
    DROP,
    REVALIDATE
}

data class GameState(
    val config: GameConfig,
    val grid: List<List<CellSymbol>>,
    val shadedRemaining: Set<Position>,
    val coins: Int = 0,
    val hearts: Int = config.startHearts,
    val timeRemainingSec: Int = config.difficulty.timeLimitSec,
    val comboCounter: Int = 0,
    val phase: EnginePhase = EnginePhase.IDLE,
    val lastEquations: List<String> = emptyList()
) {
    val isWin: Boolean = shadedRemaining.isEmpty()
    val isLose: Boolean = hearts <= 0
}

data class MoveResult(
    val accepted: Boolean,
    val poppedCount: Int,
    val equations: List<String>,
    val comboChains: Int,
    val coinGain: Int
)
