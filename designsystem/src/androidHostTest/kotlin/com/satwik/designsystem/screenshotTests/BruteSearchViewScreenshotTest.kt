package com.satwik.designsystem.screenshotTests

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
import androidx.compose.ui.test.junit4.createComposeRule
import com.satwik.designsystem.NoActionBarThemeRule
import org.junit.Rule
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w412dp-h915dp-port-mdpi")
class BruteSearchViewScreenshotTest : BruteSearchViewScreenshotScenarios() {
    private val composeTestRule = createComposeRule()

    @get:Rule
    val ruleChain: RuleChain = RuleChain.outerRule(NoActionBarThemeRule()).around(composeTestRule)

    override fun captureScreenshot(
        relativePath: String,
        target: SemanticsNodeInteractionsProvider.() -> SemanticsNodeInteraction,
        content: @Composable () -> Unit,
    ) = captureAndroidScreenshot(composeTestRule, relativePath, target, content)
}
