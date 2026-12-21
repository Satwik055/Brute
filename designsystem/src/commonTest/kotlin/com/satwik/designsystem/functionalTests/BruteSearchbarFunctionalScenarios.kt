package com.satwik.designsystem.functionalTests

import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import com.ironclad.brute.designsystem.components.BruteSearchbar
import com.ironclad.brute.designsystem.theme.BruteTheme
import kotlin.test.Test
import kotlin.test.assertEquals

/** Shared functional UI scenarios for [BruteSearchbar] across Android and iOS test runners. */
abstract class BruteSearchbarFunctionalScenarios : UiTestRunner {

    @Test
    fun searchbar_displaysProvidedHint() = runUiTest {
        setContent {
            BruteTheme {
                BruteSearchbar(
                    modifier = Modifier.testTag("searchbar"),
                    hint = "Search",
                ) {}
            }
        }

        onNodeWithText("Search", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun searchbar_noClickDoesNotInvokeCallback() = runUiTest {
        var clicks = 0

        setContent {
            BruteTheme {
                BruteSearchbar(
                    modifier = Modifier.testTag("searchbar"),
                    hint = "Search",
                ) { clicks++ }
            }
        }

        runOnIdle { assertEquals(0, clicks) }
    }

    @Test
    fun searchbar_singleClickInvokesCallback() = runUiTest {
        var clicks = 0

        setContent {
            BruteTheme {
                BruteSearchbar(
                    modifier = Modifier.testTag("searchbar"),
                    hint = "Search",
                ) { clicks++ }
            }
        }

        onNodeWithTag("searchbar").performTouchInput { click() }
        runOnIdle { assertEquals(1, clicks) }
    }

    @Test
    fun searchbar_multipleClicksInvokeCallback() = runUiTest {
        var clicks = 0

        setContent {
            BruteTheme {
                BruteSearchbar(
                    modifier = Modifier.testTag("searchbar"),
                    hint = "Search",
                ) { clicks++ }
            }
        }

        repeat(3) {
            onNodeWithTag("searchbar").performTouchInput { click() }
            mainClock.advanceTimeBy(1000L)
            waitForIdle()
        }

        runOnIdle { assertEquals(3, clicks) }
    }
}
