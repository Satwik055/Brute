package com.ironclad.brute.feature.search.integrationTests

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollToIndex
import com.ironclad.brute.core.designsystem.theme.BruteTheme
import com.ironclad.brute.feature.search.SearchResultState
import com.ironclad.brute.feature.search.SearchScreen
import com.ironclad.brute.support.fixture.StudentFixtures
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SearchScreenScrollingTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Before
    fun setup() {
        composeTestRule.setContent {
            BruteTheme {
                SearchScreen(
                    state = SearchResultState(
                        student = StudentFixtures.manyStudents
                    ),
                    searchText = "a",
                    onSearchTextChange = {},
                    autoFocus = false
                )
            }
        }
    }

    @Test
    fun scrollingDown_displaysMoreStudents() {
        val lastStudent = StudentFixtures.manyStudents.last()
        val studentTag = "search_student_${lastStudent.id}"

        composeTestRule
            .onNodeWithTag(studentTag)
            .assertIsNotDisplayed()

        composeTestRule
            .onNodeWithTag("search_student_list")
            .performScrollToIndex(
                StudentFixtures.manyStudents.lastIndex
            )

        composeTestRule
            .onNodeWithTag(studentTag)
            .assertIsDisplayed()
    }

    @Test
    fun scrollingToTop_displaysInitialStudents() {
        val firstStudent = StudentFixtures.manyStudents.first()
        val studentTag = "search_student_${firstStudent.id}"

        val studentList = composeTestRule
            .onNodeWithTag("search_student_list")

        studentList.performScrollToIndex(
            StudentFixtures.manyStudents.lastIndex
        )

        composeTestRule
            .onNodeWithTag(studentTag)
            .assertIsNotDisplayed()

        studentList.performScrollToIndex(0)

        composeTestRule
            .onNodeWithTag(studentTag)
            .assertIsDisplayed()
    }
}
