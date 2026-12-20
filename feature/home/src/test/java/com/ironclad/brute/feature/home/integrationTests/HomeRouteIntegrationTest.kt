package com.ironclad.brute.feature.home.integrationTests

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.ironclad.brute.core.designsystem.theme.BruteTheme
import com.ironclad.brute.feature.home.HomeRoute
import com.ironclad.brute.feature.home.HomeViewModel
import com.ironclad.brute.support.fake.FakeCrashReporter
import com.ironclad.brute.support.fake.FakeStudentRepository
import com.ironclad.brute.support.fixture.StudentFixtures
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class HomeRouteIntegrationTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var fakeRepository: FakeStudentRepository

    @Before
    fun setup() {
        fakeRepository = FakeStudentRepository()
    }

    @Test
    fun fetchingStudents_displaysStudentsOnHomeScreen() {
        // Arrange
        fakeRepository.students = StudentFixtures.students
        val expectedStudent = StudentFixtures.students.first()
        val studentTag = "home_student_${expectedStudent.id}"

        // Act
        composeTestRule.setContent {
            val viewModel = androidx.compose.runtime.remember {
                HomeViewModel(fakeRepository, FakeCrashReporter())
            }

            BruteTheme {
                HomeRoute(
                    homeViewModel = viewModel,
                    onSearchBarClick = {},
                    onStudentClick = {}
                )
            }
        }

        composeTestRule.waitUntil(timeoutMillis = 5000) {
            composeTestRule
                .onAllNodes(hasTestTag(studentTag))
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

        // Assert
        composeTestRule
            .onNodeWithTag(studentTag)
            .assertIsDisplayed()
            .assertTextContains(
                expectedStudent.studentName.toString().uppercase()
            )
    }

    @Test
    fun fetchingStudents_onFailure_displaysError() {
        // Arrange
        val errorMessage = "Something went wrong. Please try again."
        fakeRepository.exception = Exception("Network error")

        // Act
        composeTestRule.setContent {
            val viewModel = androidx.compose.runtime.remember {
                HomeViewModel(fakeRepository, FakeCrashReporter())
            }

            BruteTheme {
                HomeRoute(
                    homeViewModel = viewModel,
                    onSearchBarClick = {},
                    onStudentClick = {}
                )
            }
        }

        composeTestRule.waitUntil(timeoutMillis = 5000) {
            composeTestRule
                .onAllNodes(androidx.compose.ui.test.hasText(errorMessage))
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

        // Assert
        composeTestRule
            .onNodeWithText(errorMessage)
            .assertIsDisplayed()
    }

    @Test
    fun fetchingStudents_displaysLoadingIndicator() {
        // Arrange
        fakeRepository.delayMillis = 60_000L

        // Act
        composeTestRule.setContent {
            val viewModel = androidx.compose.runtime.remember {
                HomeViewModel(fakeRepository, FakeCrashReporter())
            }

            BruteTheme {
                HomeRoute(
                    homeViewModel = viewModel,
                    onSearchBarClick = {},
                    onStudentClick = {}
                )
            }
        }

        // Assert
        composeTestRule
            .onNodeWithTag("home_loading_indicator")
            .assertIsDisplayed()
    }

    @Test
    fun clickingRetryButton_afterFailure_displaysStudents() {
        fakeRepository.exception = Exception("Network error")
        val expectedStudent = StudentFixtures.students.first()
        val studentTag = "home_student_${expectedStudent.id}"

        composeTestRule.setContent {
            val viewModel = androidx.compose.runtime.remember {
                HomeViewModel(fakeRepository, FakeCrashReporter())
            }

            BruteTheme {
                HomeRoute(
                    homeViewModel = viewModel,
                    onSearchBarClick = {},
                    onStudentClick = {}
                )
            }
        }

        composeTestRule.waitUntil(timeoutMillis = 5000) {
            composeTestRule
                .onAllNodes(hasTestTag("home_retry_button"))
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

        fakeRepository.exception = null
        fakeRepository.students = StudentFixtures.students

        composeTestRule
            .onNodeWithTag("home_retry_button")
            .performClick()

        composeTestRule.waitUntil(timeoutMillis = 5000) {
            composeTestRule
                .onAllNodes(hasTestTag(studentTag))
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

        composeTestRule
            .onNodeWithTag(studentTag)
            .assertIsDisplayed()
    }
}
