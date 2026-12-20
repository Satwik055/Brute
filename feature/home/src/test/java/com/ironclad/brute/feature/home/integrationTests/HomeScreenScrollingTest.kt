package com.ironclad.brute.feature.home.integrationTests

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollToIndex
import com.ironclad.brute.core.designsystem.theme.BruteTheme
import com.ironclad.brute.feature.home.AllStudentState
import com.ironclad.brute.feature.home.HomeScreen
import com.ironclad.brute.support.fixture.StudentFixtures
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class HomeScreenScrollingTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Before
    fun setup() {
        composeTestRule.setContent {
            BruteTheme {
                HomeScreen(
                    state = AllStudentState(
                        student = StudentFixtures.manyStudents
                    ),
                    onStudentClick = {},
                    onSearchBarClick = {}
                )
            }
        }
    }

    @Test
    fun scrollingDown_displaysMoreStudents() {
        // Arrange
        val lastStudent = StudentFixtures.manyStudents.last()
        val studentTag = "home_student_${lastStudent.id}"

        composeTestRule
            .onNodeWithTag(studentTag)
            .assertIsNotDisplayed()

        // Act
        composeTestRule
            .onNodeWithTag("home_student_list")
            .performScrollToIndex(
                StudentFixtures.manyStudents.lastIndex
            )

        // Assert
        composeTestRule
            .onNodeWithTag(studentTag)
            .assertIsDisplayed()
    }

    @Test
    fun scrollingToTop_displaysInitialStudents() {
        // Arrange
        val firstStudent = StudentFixtures.manyStudents.first()
        val studentTag = "home_student_${firstStudent.id}"

        val studentList = composeTestRule
            .onNodeWithTag("home_student_list")

        studentList.performScrollToIndex(
            StudentFixtures.manyStudents.lastIndex
        )

        composeTestRule
            .onNodeWithTag(studentTag)
            .assertIsNotDisplayed()

        // Act
        studentList.performScrollToIndex(0)

        // Assert
        composeTestRule
            .onNodeWithTag(studentTag)
            .assertIsDisplayed()
    }
}
