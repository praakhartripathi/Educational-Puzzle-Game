package com.squidmath.equationswap.model

data class GameConfig(
    val rows: Int = 8,
    val cols: Int = 8,
    val difficulty: Difficulty = Difficulty.EASY,
    val startHearts: Int = 3,
    val shadedCells: Set<Position> = emptySet()
)

enum class Difficulty(
    val numberRange: IntRange,
    val operators: Set<OperatorSymbol>,
    val timeLimitSec: Int
) {
    EASY(1..5, setOf(OperatorSymbol.ADD, OperatorSymbol.SUBTRACT), 120),
    MEDIUM(1..9, setOf(OperatorSymbol.ADD, OperatorSymbol.SUBTRACT), 180),
    HARD(1..9, setOf(OperatorSymbol.ADD, OperatorSymbol.SUBTRACT, OperatorSymbol.MULTIPLY), 240)
}

data class Position(val row: Int, val col: Int)

enum class Axis {
    HORIZONTAL,
    VERTICAL
}
