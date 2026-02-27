package com.squidmath.equationswap.game

import com.squidmath.equationswap.model.CellSymbol
import com.squidmath.equationswap.model.Difficulty
import com.squidmath.equationswap.model.MoveSuggestion
import com.squidmath.equationswap.model.OperatorSymbol
import com.squidmath.equationswap.model.Position
import kotlin.random.Random

class GridManager(
    private val validator: EquationValidator = EquationValidator(),
    private val random: Random = Random.Default
) {
    fun generate(rows: Int, cols: Int, difficulty: Difficulty): MutableList<MutableList<CellSymbol>> {
        repeat(250) {
            val grid = MutableList(rows) {
                MutableList(cols) {
                    randomSymbol(difficulty)
                }
            }
            if (findAnyValidSwap(grid) != null) {
                return grid
            }
        }

        val fallback = MutableList(rows) {
            MutableList(cols) {
                randomSymbol(difficulty)
            }
        }

        injectSimpleEquation(fallback, difficulty)
        return fallback
    }

    fun areAdjacent(a: Position, b: Position): Boolean {
        val dr = kotlin.math.abs(a.row - b.row)
        val dc = kotlin.math.abs(a.col - b.col)
        return dr + dc == 1
    }

    fun swap(grid: MutableList<MutableList<CellSymbol>>, a: Position, b: Position) {
        val tmp = grid[a.row][a.col]
        grid[a.row][a.col] = grid[b.row][b.col]
        grid[b.row][b.col] = tmp
    }

    fun findAnyValidSwap(grid: MutableList<MutableList<CellSymbol>>): MoveSuggestion? {
        val rows = grid.size
        val cols = grid.firstOrNull()?.size ?: return null
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val from = Position(r, c)
                val neighbors = listOf(Position(r + 1, c), Position(r, c + 1))
                    .filter { it.row in 0 until rows && it.col in 0 until cols }
                neighbors.forEach { to ->
                    swap(grid, from, to)
                    val valid = validator.findMatches(grid).isNotEmpty()
                    swap(grid, from, to)
                    if (valid) return MoveSuggestion(from, to)
                }
            }
        }
        return null
    }

    fun applyGravityAndRefill(
        grid: MutableList<MutableList<CellSymbol?>>, 
        difficulty: Difficulty
    ): MutableList<MutableList<CellSymbol>> {
        val rows = grid.size
        val cols = grid.firstOrNull()?.size ?: 0

        for (col in 0 until cols) {
            var writeRow = rows - 1
            for (row in rows - 1 downTo 0) {
                val value = grid[row][col]
                if (value != null) {
                    grid[writeRow][col] = value
                    if (writeRow != row) grid[row][col] = null
                    writeRow--
                }
            }
            while (writeRow >= 0) {
                grid[writeRow][col] = randomSymbol(difficulty)
                writeRow--
            }
        }

        return grid.map { row -> row.map { it ?: randomSymbol(difficulty) }.toMutableList() }.toMutableList()
    }

    private fun randomSymbol(difficulty: Difficulty): CellSymbol {
        val pool = mutableListOf<CellSymbol>()
        difficulty.numberRange.forEach { n ->
            repeat(5) { pool.add(CellSymbol.Number(n)) }
        }
        difficulty.operators.forEach { op ->
            repeat(2) { pool.add(CellSymbol.Operator(op)) }
        }
        pool.add(CellSymbol.Equals)
        return pool[random.nextInt(pool.size)]
    }

    private fun injectSimpleEquation(grid: MutableList<MutableList<CellSymbol>>, difficulty: Difficulty) {
        val r = random.nextInt(grid.size)
        if (grid.firstOrNull()?.size ?: 0 < 3) return
        val c = random.nextInt(grid.first().size - 2)
        val value = difficulty.numberRange.first
        grid[r][c] = CellSymbol.Number(value)
        grid[r][c + 1] = CellSymbol.Equals
        grid[r][c + 2] = CellSymbol.Number(value)
    }
}
