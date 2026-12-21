package com.satwik.designsystem.screenshotTests

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
import androidx.compose.ui.test.runComposeUiTest
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.RoborazziOptions
import io.github.takahirom.roborazzi.captureRoboImage

@OptIn(ExperimentalTestApi::class, ExperimentalRoborazziApi::class)
internal fun captureIosScreenshot(
    relativePath: String,
    target: SemanticsNodeInteractionsProvider.() -> SemanticsNodeInteraction,
    content: @Composable () -> Unit,
) = runComposeUiTest {
    setContent(content)
    waitForIdle()
    target().captureRoboImage(
        this,
        filePath = relativePath,
        roborazziOptions = RoborazziOptions(
            compareOptions = RoborazziOptions.CompareOptions(changeThreshold = 0.001f),
        ),
    )
}
