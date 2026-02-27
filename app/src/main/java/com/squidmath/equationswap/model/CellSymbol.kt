package com.squidmath.equationswap.model

enum class OperatorSymbol(val glyph: String) {
    ADD("+"),
    SUBTRACT("-"),
    MULTIPLY("*")
}

sealed interface CellSymbol {
    data class Number(val value: Int) : CellSymbol
    data class Operator(val op: OperatorSymbol) : CellSymbol
    data object Equals : CellSymbol
}

fun CellSymbol.display(): String = when (this) {
    is CellSymbol.Number -> value.toString()
    is CellSymbol.Operator -> op.glyph
    CellSymbol.Equals -> "="
}
