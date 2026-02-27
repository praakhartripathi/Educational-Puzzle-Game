package com.squidmath.equationswap

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.squidmath.equationswap.ui.GameScreen
import com.squidmath.equationswap.ui.GameViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: GameViewModel = viewModel()
            val ui by vm.ui.collectAsState()
            GameScreen(
                state = ui,
                onCellTap = vm::onCellTap,
                onHelp = vm::onUseHelp,
                onFreeze = vm::onUseFreeze
            )
        }
    }
}
