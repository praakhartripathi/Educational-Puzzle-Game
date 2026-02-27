package com.squidmath.equationswap.model

data class EquationMatch(
    val positions: List<Position>,
    val axis: Axis,
    val text: String,
    val coinReward: Int
)

data class MoveSuggestion(
    val from: Position,
    val to: Position
)
