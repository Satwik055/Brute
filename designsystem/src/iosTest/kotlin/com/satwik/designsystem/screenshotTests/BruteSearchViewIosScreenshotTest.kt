package com.satwik.designsystem.screenshotTests

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.SemanticsNodeInteractionsProvider

class BruteSearchViewIosScreenshotTest : BruteSearchViewScreenshotScenarios() {
    override fun captureScreenshot(
        relativePath: String,
        target: SemanticsNodeInteractionsProvider.() -> SemanticsNodeInteraction,
        content: @Composable () -> Unit,
    ) = captureIosScreenshot(relativePath, target, content)
}
