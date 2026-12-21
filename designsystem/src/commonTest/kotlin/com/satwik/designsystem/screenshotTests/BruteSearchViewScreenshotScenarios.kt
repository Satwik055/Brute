package com.satwik.designsystem.screenshotTests

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.ironclad.brute.designsystem.components.BruteSearchView
import com.ironclad.brute.designsystem.theme.Black
import com.ironclad.brute.designsystem.theme.BruteTheme
import kotlin.test.Test

/** Shared screenshot scenarios for [BruteSearchView] across Android and iOS test runners. */
abstract class BruteSearchViewScreenshotScenarios : ScreenshotCapture {

    private val defaultHint = "Search students"
    private val defaultValue = "Aarav Sharma"
    private val longValue = "Sri Venkata Satyanarayana Rao Sharma"
    private val longHint = "Search by student name or roll number"

    private fun capture(
        width: Int,
        scenario: String,
        value: String,
        hint: String,
    ) {
        captureScreenshot(
            relativePath = "brute_search_view/${width}dp_$scenario.png",
            target = { onNodeWithTag("search_view") },
        ) {
            BruteTheme {
                BruteSearchView(
                    modifier = Modifier
                        .width(width.dp)
                        .background(Black)
                        .testTag("search_view"),
                    value = value,
                    autoFocus = false,
                    onValueChange = {},
                    hint = hint,
                )
            }
        }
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
