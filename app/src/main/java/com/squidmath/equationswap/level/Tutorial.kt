package com.squidmath.equationswap.level

data class TutorialStep(
    val title: String,
    val description: String
)

object TutorialDefinition {
    val steps: List<TutorialStep> = listOf(
        TutorialStep("Swap Cells", "Tap two adjacent cells to perform a swap."),
        TutorialStep("Build Equations", "Create horizontal or vertical equations like 2+3=5."),
        TutorialStep("Use Help", "Help highlights a valid swap when you are stuck."),
        TutorialStep("Freeze Timer", "Freeze pauses the timer for a short duration."),
        TutorialStep("Clear Shaded Cells", "Popping symbols on shaded tiles clears objectives.")
    )
}
