package com.satwik.designsystem.functionalTests

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.MainTestClock
import androidx.compose.ui.test.SemanticsNodeInteractionsProvider

/** Platform hook for running a Compose UI functional test on Android (Robolectric) or iOS Simulator. */
interface UiTestRunner {
    /** Executes [block] inside the platform's Compose UI test environment. */
    fun runUiTest(block: UiTestScope.() -> Unit)
}

/** Minimal cross-platform wrapper around Compose UI test interactions and clock control. */
interface UiTestScope : SemanticsNodeInteractionsProvider {
    val mainClock: MainTestClock
    fun setContent(content: @Composable () -> Unit)
    fun waitForIdle()
    fun runOnIdle(action: () -> Unit)
}
