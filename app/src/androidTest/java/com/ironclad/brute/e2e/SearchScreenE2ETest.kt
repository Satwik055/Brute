
package com.ironclad.brute.e2e

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.ironclad.brute.core.main.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SearchScreenE2ETest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun searchingUnmatchedQuery_displaysNoResultFound() {
        val query = "zzzxq987654321"

        composeTestRule
            .onNodeWithTag("home_search_bar")
            .performClick()

        composeTestRule
            .onNodeWithTag("search_input")
            .performTextInput(query)

        composeTestRule.waitUntil(timeoutMillis = 15_000) {
            composeTestRule
                .onAllNodesWithText("No result found")
                .fetchSemanticsNodes().isNotEmpty()
        }

        composeTestRule
            .onNodeWithText("No result found")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithTag("search_student_list")
            .assertDoesNotExist()

        composeTestRule
            .onNodeWithTag("search_loading_indicator")
            .assertDoesNotExist()
    }

    @Test
    fun selectingSearchResult_displaysStudentDetails() {
        val query = "kshitiz"
        val studentId = 1

        composeTestRule
            .onNodeWithTag("home_search_bar")
            .performClick()

        composeTestRule
            .onNodeWithTag("search_input")
            .performTextInput(query)

        composeTestRule.waitUntil(timeoutMillis = 15_000) {
            composeTestRule
                .onAllNodesWithTag("search_student_list")
                .fetchSemanticsNodes().isNotEmpty()
        }

        composeTestRule
            .onNodeWithTag("search_student_list")
            .performScrollToNode(
                hasTestTag("search_student_$studentId")
            )

        composeTestRule
            .onNodeWithTag("search_student_$studentId")
            .performClick()

        composeTestRule.waitUntil(timeoutMillis = 15_000) {
            composeTestRule
                .onAllNodesWithTag("detail_student_content")
                .fetchSemanticsNodes().isNotEmpty()
        }

        composeTestRule
            .onNodeWithTag("detail_student_content")
            .assertIsDisplayed()
    }

    @Test
    fun searchingStudent_displaysSearchResults() {
        val query = "krish"

        composeTestRule
            .onNodeWithTag("home_search_bar")
            .performClick()

        composeTestRule
            .onNodeWithTag("search_input")
            .performTextInput(query)

        composeTestRule.waitUntil(timeoutMillis = 15_000) {
            composeTestRule
                .onAllNodesWithTag("search_student_list")
                .fetchSemanticsNodes().isNotEmpty()
        }

        composeTestRule
            .onNodeWithTag("search_student_list")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithTag("search_loading_indicator")
            .assertDoesNotExist()
    }
}
