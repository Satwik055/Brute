package com.satwik.designsystem.functionalTests

import androidx.compose.ui.test.junit4.createComposeRule
import com.satwik.designsystem.NoActionBarThemeRule
import org.junit.Rule
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BruteSearchViewFunctionalTest : BruteSearchViewFunctionalScenarios() {
    private val composeTestRule = createComposeRule()

    @get:Rule
    val ruleChain: RuleChain = RuleChain.outerRule(NoActionBarThemeRule()).around(composeTestRule)

    override fun runUiTest(block: UiTestScope.() -> Unit) = runAndroidUiTest(composeTestRule, block)
}
