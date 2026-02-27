package com.squidmath.equationswap.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun GameScreen(
    state: GameUiState,
    onCellTap: (Int, Int) -> Unit,
    onHelp: () -> Unit,
    onFreeze: () -> Unit
) {
    val gradient = Brush.linearGradient(listOf(Color(0xFF0F172A), Color(0xFF1E293B)))
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(gradient)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TopBar(state)
        ControlBar(onHelp, onFreeze, state.freezeRemaining)
        Grid(state, onCellTap)
        if (state.equations.isNotEmpty()) {
            Text(
                text = "Last: ${state.equations.takeLast(2).joinToString()} ",
                color = Color(0xFFE2E8F0),
                style = MaterialTheme.typography.bodySmall
            )
        }
        if (state.win) {
            Text("Level Complete", color = Color(0xFF22C55E), fontWeight = FontWeight.Bold)
        }
        if (state.gameOver) {
            Text("Game Over", color = Color(0xFFEF4444), fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun TopBar(state: GameUiState) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Hearts ${state.hearts}", color = Color.White)
        Text("Time ${state.timerSec}s", color = Color.White, fontWeight = FontWeight.Bold)
        Text("Coins ${state.coins}", color = Color.White)
    }
    Text(
        text = "Shaded left: ${state.shadedRemaining} | Combo: ${state.combo}",
        color = Color(0xFFCBD5E1),
        style = MaterialTheme.typography.bodySmall
    )
}

@Composable
private fun ControlBar(onHelp: () -> Unit, onFreeze: () -> Unit, freezeRemaining: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(onClick = onHelp) { Text("Help") }
        Button(onClick = onFreeze) { Text(if (freezeRemaining > 0) "Freeze ${freezeRemaining}s" else "Freeze") }
    }
}

@Composable
private fun Grid(state: GameUiState, onCellTap: (Int, Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        for (r in state.grid.indices) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                for (c in state.grid[r].indices) {
                    val selected = state.selected?.row == r && state.selected?.col == c
                    val hinted = state.helpSuggestion?.let {
                        (it.first.row == r && it.first.col == c) || (it.second.row == r && it.second.col == c)
                    } == true
                    val color = when {
                        selected -> Color(0xFF0EA5E9)
                        hinted -> Color(0xFF22C55E)
                        else -> Color(0xFF334155)
                    }
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(color, RoundedCornerShape(8.dp))
                            .border(1.dp, Color(0xFF94A3B8), RoundedCornerShape(8.dp))
                            .clickable { onCellTap(r, c) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = state.grid[r][c],
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}
