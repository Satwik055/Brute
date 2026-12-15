package com.satwik.designsystem.components.brute_searchbar.screenshotTests

import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.captureRoboImage
import com.ironclad.brute.core.designsystem.components.BruteSearchbar
import com.ironclad.brute.core.designsystem.theme.BruteTheme
import com.satwik.designsystem.NoActionBarThemeRule
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Captures [BruteSearchbar] across default, long-hint, and empty-hint states at 360 dp and 200 dp. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w412dp-h915dp-port-mdpi")
class BruteSearchbarScreenshotTest {

    private val compose = createComposeRule()

    @get:Rule
    val ruleChain: RuleChain = RuleChain.outerRule(NoActionBarThemeRule()).around(compose)

    private val defaultHint = "Search"
    private val longHint = "Search by student name or roll number"

    private fun capture(
        width: Int,
        scenario: String,
        hint: String
    ) {
        compose.setContent {
            BruteTheme {
                BruteSearchbar(
                    modifier = Modifier
                        .width(width.dp)
                        .testTag("searchbar"),
                    hint = hint,
                    onClick = {}
                )
            }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("searchbar").captureRoboImage(
            filePath = "src/test/java/com/satwik/designsystem/components/brute_searchbar/screenshotTests/golden/${width}dp_$scenario.png",
            roborazziOptions = RoborazziOptions(
                compareOptions = RoborazziOptions.CompareOptions(changeThreshold = 0.001f)
            )
        )
    }

    @Test
    fun searchbar_360dp_default() {
        capture(360, "default", defaultHint)
    }

    @Test
    fun searchbar_360dp_long_hint() {
        capture(360, "long_hint", longHint)
    }

    @Test
    fun searchbar_360dp_empty_hint() {
        capture(360, "empty_hint", "")
    }

    @Test
    fun searchbar_200dp_default() {
        capture(200, "default", defaultHint)
    }

    @Test
    fun searchbar_200dp_long_hint() {
        capture(200, "long_hint", longHint)
    }

    @Test
    fun searchbar_200dp_empty_hint() {
        capture(200, "empty_hint", "")
    }
}
