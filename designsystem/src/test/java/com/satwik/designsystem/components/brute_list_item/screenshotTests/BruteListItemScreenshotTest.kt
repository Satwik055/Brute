package com.satwik.designsystem.components.brute_list_item.screenshotTests

import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.ironclad.brute.core.designsystem.components.BruteListItem
import com.ironclad.brute.core.designsystem.theme.BruteTheme
import com.satwik.designsystem.NoActionBarThemeRule
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.width
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.captureRoboImage
import com.ironclad.brute.core.designsystem.theme.onSurface
import org.robolectric.annotation.GraphicsMode

/** Captures the whole row, including its padding, at two constrained widths. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w412dp-h915dp-port-mdpi")
class BruteListItemScreenshotTest {
    private val compose = createComposeRule()

    @get:Rule
    val ruleChain: RuleChain = RuleChain.outerRule(NoActionBarThemeRule()).around(compose)

    private val defaultName = "AARAV SHARMA"
    private val defaultRoll = "2023/3434"
    private val longName = "SRI VENKATA SATYANARAYANA RAO SHARMA"
    private val longRoll = "2023/BTECH/COMPUTER-SCIENCE/00012345"

    private fun capture(
        width: Int,
        scenario: String,
        name: String,
        roll: String
    ) {
        compose.setContent {
            BruteTheme {
                BruteListItem(
                    modifier = Modifier.width(width.dp).background(onSurface).testTag("student"),
                    name = name,
                    roll = roll,
                    onClick = {}
                )
            }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("student").captureRoboImage(
            filePath = "src/test/java/com/satwik/designsystem/components/brute_list_item/screenshotTests/golden/${width}dp_$scenario.png",
            roborazziOptions = RoborazziOptions(
                compareOptions = RoborazziOptions.CompareOptions(changeThreshold = 0.001f)
            )
        )
    }

    @Test
    fun listItem_360dp_default() {
        capture(360, "default", defaultName, defaultRoll)
    }

    @Test
    fun listItem_360dp_long_name_and_roll() {
        capture(360, "long_name_and_roll", longName, longRoll)
    }

    @Test
    fun listItem_360dp_empty_name_and_roll() {
        capture(360, "empty_name_and_roll", "", "")
    }

    @Test
    fun listItem_200dp_default() {
        capture(200, "default", defaultName, defaultRoll)
    }

    @Test
    fun listItem_200dp_long_name_and_roll() {
        capture(200, "long_name_and_roll", longName, longRoll)
    }

    @Test
    fun listItem_200dp_empty_name_and_roll() {
        capture(200, "empty_name_and_roll", "", "")
    }
}
