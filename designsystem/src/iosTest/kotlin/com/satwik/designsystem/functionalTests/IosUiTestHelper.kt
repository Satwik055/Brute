package com.satwik.designsystem.functionalTests

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.MainTestClock
import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
import androidx.compose.ui.test.runComposeUiTest

@OptIn(ExperimentalTestApi::class)
internal fun runIosUiTest(block: UiTestScope.() -> Unit) = runComposeUiTest {
    val test = this
    val scope = object : UiTestScope, SemanticsNodeInteractionsProvider by test {
        override val mainClock: MainTestClock get() = test.mainClock
        override fun setContent(content: @Composable () -> Unit) = test.setContent(content)
        override fun waitForIdle() = test.waitForIdle()
        override fun runOnIdle(action: () -> Unit) {
            test.runOnIdle(action)
        }
    }
    scope.block()
}
