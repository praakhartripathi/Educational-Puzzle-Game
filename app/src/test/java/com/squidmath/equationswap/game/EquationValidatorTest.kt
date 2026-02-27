package com.squidmath.equationswap.game

import com.squidmath.equationswap.model.CellSymbol
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EquationValidatorTest {
    private val validator = EquationValidator()

    @Test
    fun detectsSimpleEquality() {
        val grid = listOf(
            listOf(CellSymbol.Number(1), CellSymbol.Equals, CellSymbol.Number(1))
        )

        val matches = validator.findMatches(grid)

        assertEquals(1, matches.size)
        assertEquals("1=1", matches.first().text)
        assertEquals(1, matches.first().coinReward)
    }

    @Test
    fun detectsAdditionEquation() {
        val grid = listOf(
            listOf(
                CellSymbol.Number(2),
                CellSymbol.Operator(com.squidmath.equationswap.model.OperatorSymbol.ADD),
                CellSymbol.Number(3),
                CellSymbol.Equals,
                CellSymbol.Number(5)
            )
        )

        val matches = validator.findMatches(grid)

        assertTrue(matches.any { it.text == "2+3=5" })
    }
}
