package com.squidmath.equationswap.game

import com.squidmath.equationswap.model.CellSymbol
import com.squidmath.equationswap.model.OperatorSymbol

class ExpressionEvaluator {
    fun evaluate(tokens: List<CellSymbol>): Int? {
        if (tokens.isEmpty()) return null
        if (tokens.size % 2 == 0) return null
        if (tokens.first() !is CellSymbol.Number || tokens.last() !is CellSymbol.Number) return null

        val numbers = mutableListOf<Int>()
        val operators = mutableListOf<OperatorSymbol>()

        tokens.forEachIndexed { index, token ->
            if (index % 2 == 0) {
                val n = (token as? CellSymbol.Number)?.value ?: return null
                numbers.add(n)
            } else {
                val op = (token as? CellSymbol.Operator)?.op ?: return null
                operators.add(op)
            }
        }

        if (numbers.size != operators.size + 1) return null

        val collapsedNumbers = mutableListOf<Int>()
        val collapsedOps = mutableListOf<OperatorSymbol>()
        var rolling = numbers[0]

        operators.forEachIndexed { i, op ->
            val next = numbers[i + 1]
            if (op == OperatorSymbol.MULTIPLY) {
                rolling *= next
            } else {
                collapsedNumbers.add(rolling)
                collapsedOps.add(op)
                rolling = next
            }
        }
        collapsedNumbers.add(rolling)

        var result = collapsedNumbers.first()
        collapsedOps.forEachIndexed { i, op ->
            val rhs = collapsedNumbers[i + 1]
            result = when (op) {
                OperatorSymbol.ADD -> result + rhs
                OperatorSymbol.SUBTRACT -> result - rhs
                OperatorSymbol.MULTIPLY -> error("Multiplication should have been collapsed")
            }
        }

        return result
    }
}
