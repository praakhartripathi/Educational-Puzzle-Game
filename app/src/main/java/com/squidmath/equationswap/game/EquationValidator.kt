package com.squidmath.equationswap.game

import com.squidmath.equationswap.model.Axis
import com.squidmath.equationswap.model.CellSymbol
import com.squidmath.equationswap.model.EquationMatch
import com.squidmath.equationswap.model.Position
import com.squidmath.equationswap.model.display

class EquationValidator(
    private val evaluator: ExpressionEvaluator = ExpressionEvaluator()
) {
    fun findMatches(grid: List<List<CellSymbol>>): List<EquationMatch> {
        val matches = mutableListOf<EquationMatch>()
        val dedupe = mutableSetOf<String>()

        val rows = grid.size
        val cols = grid.firstOrNull()?.size ?: 0
        if (rows == 0 || cols == 0) return emptyList()

        for (r in 0 until rows) {
            for (start in 0 until cols) {
                for (len in 3..7) {
                    val end = start + len
                    if (end > cols) continue
                    val positions = (start until end).map { Position(r, it) }
                    evaluateWindow(grid, positions, Axis.HORIZONTAL)?.let {
                        val key = it.positions.joinToString(";") { p -> "${p.row},${p.col}" }
                        if (dedupe.add(key)) matches.add(it)
                    }
                }
            }
        }

        for (c in 0 until cols) {
            for (start in 0 until rows) {
                for (len in 3..7) {
                    val end = start + len
                    if (end > rows) continue
                    val positions = (start until end).map { Position(it, c) }
                    evaluateWindow(grid, positions, Axis.VERTICAL)?.let {
                        val key = it.positions.joinToString(";") { p -> "${p.row},${p.col}" }
                        if (dedupe.add(key)) matches.add(it)
                    }
                }
            }
        }

        return matches
    }

    private fun evaluateWindow(
        grid: List<List<CellSymbol>>,
        positions: List<Position>,
        axis: Axis
    ): EquationMatch? {
        val tokens = positions.map { grid[it.row][it.col] }
        val equalsIdx = tokens.withIndex().filter { it.value == CellSymbol.Equals }.map { it.index }
        if (equalsIdx.size != 1) return null

        val split = equalsIdx.first()
        if (split == 0 || split == tokens.lastIndex) return null

        val left = tokens.subList(0, split)
        val right = tokens.subList(split + 1, tokens.size)

        val leftValue = evaluator.evaluate(left) ?: return null
        val rightValue = evaluator.evaluate(right) ?: return null

        if (leftValue != rightValue) return null

        val coinReward = when (positions.size) {
            3 -> 1
            5 -> 2
            else -> 3
        }

        val text = tokens.joinToString("") { it.display() }

        return EquationMatch(
            positions = positions,
            axis = axis,
            text = text,
            coinReward = coinReward
        )
    }
}
