package com.satwik.designsystem.functionalTests

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.test.MainTestClock
import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.PreviewContextConfigurationEffect

@OptIn(ExperimentalResourceApi::class)
internal fun runAndroidUiTest(
    composeTestRule: ComposeContentTestRule,
    block: UiTestScope.() -> Unit,
) {
    val scope = object : UiTestScope, SemanticsNodeInteractionsProvider by composeTestRule {
        override val mainClock: MainTestClock get() = composeTestRule.mainClock
        override fun setContent(content: @Composable () -> Unit) {
            composeTestRule.setContent {
                // Robolectric does not invoke Compose Resources' AndroidContextProvider automatically,
                // and PreviewContextConfigurationEffect() only sets it when LocalInspectionMode is true.
                CompositionLocalProvider(LocalInspectionMode provides true) {
                    PreviewContextConfigurationEffect()
                }
                content()
            }
        }
        override fun waitForIdle() = composeTestRule.waitForIdle()
        override fun runOnIdle(action: () -> Unit) {
            composeTestRule.runOnIdle(action)
        }
    }
    scope.block()
}
