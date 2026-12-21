package com.satwik.designsystem.functionalTests

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import com.ironclad.brute.designsystem.components.BruteSearchView
import com.ironclad.brute.designsystem.theme.BruteTheme
import kotlin.test.Test
import kotlin.test.assertEquals

/** Shared functional UI scenarios for [BruteSearchView] across Android and iOS test runners. */
abstract class BruteSearchViewFunctionalScenarios : UiTestRunner {

    @Test
    fun searchView_displaysProvidedHintWhenEmpty() = runUiTest {
        var text by mutableStateOf("")

        setContent {
            BruteTheme {
                BruteSearchView(
                    modifier = Modifier.testTag("search_view"),
                    value = text,
                    autoFocus = false,
                    onValueChange = { text = it },
                    hint = "Search students",
                )
            }
        }

        onNodeWithText("Search students", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun searchView_initialValueDisplayedWithoutInvokingCallback() = runUiTest {
        var changes = 0
        var text by mutableStateOf("Aarav")

        setContent {
            BruteTheme {
                BruteSearchView(
                    modifier = Modifier.testTag("search_view"),
                    value = text,
                    autoFocus = false,
                    onValueChange = {
                        text = it
                        changes++
                    },
                    hint = "Search students",
                )
            }
        }

        onNodeWithTag("search_view").assertTextEquals("Aarav")
        runOnIdle { assertEquals(0, changes) }
    }

    @Test
    fun searchView_autoFocusTrueRequestsFocus() = runUiTest {
        var text by mutableStateOf("")

        setContent {
            BruteTheme {
                BruteSearchView(
                    modifier = Modifier.testTag("search_view"),
                    value = text,
                    autoFocus = true,
                    onValueChange = { text = it },
                    hint = "Search students",
                )
            }
        }

        onNodeWithTag("search_view").assertIsFocused()
    }

    @Test
    fun searchView_autoFocusFalseDoesNotRequestFocus() = runUiTest {
        var text by mutableStateOf("")

        setContent {
            BruteTheme {
                BruteSearchView(
                    modifier = Modifier.testTag("search_view"),
                    value = text,
                    autoFocus = false,
                    onValueChange = { text = it },
                    hint = "Search students",
                )
            }
        }

        onNodeWithTag("search_view").assertIsNotFocused()
    }
}
