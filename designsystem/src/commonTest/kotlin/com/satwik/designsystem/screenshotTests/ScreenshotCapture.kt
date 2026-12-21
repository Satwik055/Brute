package com.satwik.designsystem.screenshotTests

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.SemanticsNodeInteractionsProvider

/** Platform hook for rendering a composable and capturing a screenshot of a selected node. */
interface ScreenshotCapture {
    /** Renders [content], waits for idle, selects the node via [target], and captures at [relativePath]. */
    fun captureScreenshot(
        relativePath: String,
        target: SemanticsNodeInteractionsProvider.() -> SemanticsNodeInteraction,
        content: @Composable () -> Unit,
    )
}
