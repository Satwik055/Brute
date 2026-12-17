package com.satwik.designsystem.components.brute_searchbar.functionalTests

import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import com.ironclad.brute.core.designsystem.components.BruteSearchbar
import com.ironclad.brute.core.designsystem.theme.BruteTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Checks hint rendering and click delivery on [BruteSearchbar]. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BruteSearchbarFunctionalTest {

    @get:Rule
    val compose = createComposeRule()

    private var clicks = 0
    private val searchbar get() = compose.onNodeWithTag("searchbar")

    private fun renderSearchbar(hint: String = "Search") {
        compose.setContent {
            BruteTheme {
                BruteSearchbar(
                    modifier = Modifier.testTag("searchbar"),
                    hint = hint,
                    onClick = { clicks++ }
                )
            }
        }
    }

    private fun assertClicks(expected: Int) {
        compose.runOnIdle { assertEquals(expected, clicks) }
    }

    @Test
    fun searchbar_displaysProvidedHint() {
        renderSearchbar(hint = "Search")
        compose.onNodeWithText("Search", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun searchbar_noClickDoesNotInvokeCallback() {
        renderSearchbar()
        assertClicks(0)
    }

    @Test
    fun searchbar_singleClickInvokesCallback() {
        renderSearchbar()
        searchbar.performTouchInput { click() }
        assertClicks(1)
    }

    @Test
    fun searchbar_multipleClicksInvokeCallback() {
        renderSearchbar()
        repeat(3) {
            searchbar.performTouchInput { click() }
            compose.mainClock.advanceTimeBy(1000L)
            compose.waitForIdle()
        }
        assertClicks(3)
    }
}
