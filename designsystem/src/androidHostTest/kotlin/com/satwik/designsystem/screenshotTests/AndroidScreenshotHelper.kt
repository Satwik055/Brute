package com.satwik.designsystem.screenshotTests

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.captureRoboImage
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.PreviewContextConfigurationEffect

@OptIn(ExperimentalResourceApi::class)
internal fun captureAndroidScreenshot(
    composeTestRule: ComposeContentTestRule,
    relativePath: String,
    target: SemanticsNodeInteractionsProvider.() -> SemanticsNodeInteraction,
    content: @Composable () -> Unit,
) {
    composeTestRule.setContent {
        // Robolectric does not invoke Compose Resources' AndroidContextProvider automatically,
        // and PreviewContextConfigurationEffect() only sets it when LocalInspectionMode is true.
        CompositionLocalProvider(LocalInspectionMode provides true) {
            PreviewContextConfigurationEffect()
        }
        content()
    }
    composeTestRule.waitForIdle()
    composeTestRule.target().captureRoboImage(
        filePath = "src/androidHostTest/kotlin/com/satwik/designsystem/screenshotTests/golden/$relativePath",
        roborazziOptions = RoborazziOptions(
            compareOptions = RoborazziOptions.CompareOptions(changeThreshold = 0.001f),
        ),
    )
}
