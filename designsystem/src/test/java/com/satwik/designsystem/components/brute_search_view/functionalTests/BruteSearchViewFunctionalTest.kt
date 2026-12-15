package com.satwik.designsystem.components.brute_search_view.functionalTests

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import com.ironclad.brute.core.designsystem.components.BruteSearchView
import com.ironclad.brute.core.designsystem.theme.BruteTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Checks hint rendering, initial value rendering, and auto-focus behavior on [BruteSearchView]. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BruteSearchViewFunctionalTest {

    @get:Rule
    val compose = createComposeRule()

    private val searchField get() = compose.onNodeWithTag("search_view")

    private fun renderControlledSearchView(
        initialValue: String = "",
        hint: String = "Search students",
        autoFocus: Boolean = false,
        onValueChanged: (String) -> Unit = {}
    ) {
        var text by mutableStateOf(initialValue)
        compose.setContent {
            BruteTheme {
                BruteSearchView(
                    modifier = Modifier.testTag("search_view"),
                    value = text,
                    autoFocus = autoFocus,
                    onValueChange = {
                        text = it
                        onValueChanged(it)
                    },
                    hint = hint
                )
            }
        }
    }

    @Test
    fun searchView_displaysProvidedHintWhenEmpty() {
        renderControlledSearchView(initialValue = "", hint = "Search students")
        compose.onNodeWithText("Search students", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun searchView_initialValueDisplayedWithoutInvokingCallback() {
        var changes = 0
        renderControlledSearchView(
            initialValue = "Aarav",
            onValueChanged = { changes++ }
        )

        searchField.assertTextEquals("Aarav")
        compose.runOnIdle { assertEquals(0, changes) }
    }

    @Test
    fun searchView_autoFocusTrueRequestsFocus() {
        renderControlledSearchView(autoFocus = true)
        searchField.assertIsFocused()
    }

    @Test
    fun searchView_autoFocusFalseDoesNotRequestFocus() {
        renderControlledSearchView(autoFocus = false)
        searchField.assertIsNotFocused()
    }
}
