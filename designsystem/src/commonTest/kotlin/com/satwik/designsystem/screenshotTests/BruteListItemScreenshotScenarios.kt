package com.satwik.designsystem.screenshotTests

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.ironclad.brute.designsystem.components.BruteListItem
import com.ironclad.brute.designsystem.theme.BruteTheme
import com.ironclad.brute.designsystem.theme.onSurface
import kotlin.test.Test

/** Shared screenshot scenarios for [BruteListItem] across Android and iOS test runners. */
abstract class BruteListItemScreenshotScenarios : ScreenshotCapture {

    private val defaultName = "AARAV SHARMA"
    private val defaultRoll = "2023/3434"
    private val longName = "SRI VENKATA SATYANARAYANA RAO SHARMA"
    private val longRoll = "2023/BTECH/COMPUTER-SCIENCE/00012345"

    private fun capture(
        width: Int,
        scenario: String,
        name: String,
        roll: String,
    ) {
        captureScreenshot(
            relativePath = "brute_list_item/${width}dp_$scenario.png",
            target = { onNodeWithTag("student") },
        ) {
            BruteTheme {
                BruteListItem(
                    modifier = Modifier.width(width.dp).background(onSurface).testTag("student"),
                    name = name,
                    roll = roll,
                    onClick = {},
                )
            }
        }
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
