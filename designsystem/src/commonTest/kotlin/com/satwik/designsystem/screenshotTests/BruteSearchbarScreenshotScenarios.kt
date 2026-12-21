package com.satwik.designsystem.screenshotTests

import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.ironclad.brute.designsystem.components.BruteSearchbar
import com.ironclad.brute.designsystem.theme.BruteTheme
import kotlin.test.Test

/** Shared screenshot scenarios for [BruteSearchbar] across Android and iOS test runners. */
abstract class BruteSearchbarScreenshotScenarios : ScreenshotCapture {

    private val defaultHint = "Search"
    private val longHint = "Search by student name or roll number"

    private fun capture(
        width: Int,
        scenario: String,
        hint: String,
    ) {
        captureScreenshot(
            relativePath = "brute_searchbar/${width}dp_$scenario.png",
            target = { onNodeWithTag("searchbar") },
        ) {
            BruteTheme {
                BruteSearchbar(
                    modifier = Modifier
                        .width(width.dp)
                        .testTag("searchbar"),
                    hint = hint,
                ) {}
            }
        }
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
