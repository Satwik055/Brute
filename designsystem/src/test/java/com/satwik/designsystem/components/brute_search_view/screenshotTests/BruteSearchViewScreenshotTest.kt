package com.satwik.designsystem.components.brute_search_view.screenshotTests

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.captureRoboImage
import com.ironclad.brute.core.designsystem.components.BruteSearchView
import com.ironclad.brute.core.designsystem.theme.Black
import com.ironclad.brute.core.designsystem.theme.BruteTheme
import com.satwik.designsystem.NoActionBarThemeRule
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Captures [BruteSearchView] across hint and value states at 360 dp and 200 dp on a Black background. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w412dp-h915dp-port-mdpi")
class BruteSearchViewScreenshotTest {

    private val compose = createComposeRule()

    @get:Rule
    val ruleChain: RuleChain = RuleChain.outerRule(NoActionBarThemeRule()).around(compose)

    private val defaultHint = "Search students"
    private val defaultValue = "Aarav Sharma"
    private val longValue = "Sri Venkata Satyanarayana Rao Sharma"
    private val longHint = "Search by student name or roll number"

    private fun capture(
        width: Int,
        scenario: String,
        value: String,
        hint: String
    ) {
        compose.setContent {
            BruteTheme {
                BruteSearchView(
                    modifier = Modifier
                        .width(width.dp)
                        .background(Black)
                        .testTag("search_view"),
                    value = value,
                    autoFocus = false,
                    onValueChange = {},
                    hint = hint
                )
            }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("search_view").captureRoboImage(
            filePath = "src/test/java/com/satwik/designsystem/components/brute_search_view/screenshotTests/golden/${width}dp_$scenario.png",
            roborazziOptions = RoborazziOptions(
                compareOptions = RoborazziOptions.CompareOptions(changeThreshold = 0.001f)
            )
        )
    }

    @Test
    fun searchView_360dp_defaultHint() {
        capture(360, "default_hint", value = "", hint = defaultHint)
    }

    @Test
    fun searchView_360dp_defaultValue() {
        capture(360, "default_value", value = defaultValue, hint = defaultHint)
    }

    @Test
    fun searchView_360dp_longValue() {
        capture(360, "long_value", value = longValue, hint = defaultHint)
    }

    @Test
    fun searchView_360dp_longHint() {
        capture(360, "long_hint", value = "", hint = longHint)
    }

    @Test
    fun searchView_200dp_defaultHint() {
        capture(200, "default_hint", value = "", hint = defaultHint)
    }

    @Test
    fun searchView_200dp_defaultValue() {
        capture(200, "default_value", value = defaultValue, hint = defaultHint)
    }

    @Test
    fun searchView_200dp_longValue() {
        capture(200, "long_value", value = longValue, hint = defaultHint)
    }

    @Test
    fun searchView_200dp_longHint() {
        capture(200, "long_hint", value = "", hint = longHint)
    }
}
