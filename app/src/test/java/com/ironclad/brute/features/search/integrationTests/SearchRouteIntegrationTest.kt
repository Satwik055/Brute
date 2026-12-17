package com.ironclad.brute.features.search.integrationTests

import androidx.compose.runtime.remember
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.navigation.compose.rememberNavController
import com.ironclad.brute.core.designsystem.theme.BruteTheme
import com.ironclad.brute.features.search.SearchRoute
import com.ironclad.brute.features.search.SearchScreenViewModel
import com.ironclad.brute.support.fake.FakeAnalyticsTracker
import com.ironclad.brute.support.fake.FakeCrashReporter
import com.ironclad.brute.support.fake.FakeStudentRepository
import com.ironclad.brute.support.fixture.StudentFixtures
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SearchRouteIntegrationTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeRepository: FakeStudentRepository
    private val fakeAnalyticsTracker = FakeAnalyticsTracker()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        fakeRepository = FakeStudentRepository()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun typingQuery_displaysMatchingStudentsOnSearchScreen() {
        fakeRepository.students = StudentFixtures.students
        val expectedStudent = StudentFixtures.students.first()
        val studentTag = "search_student_${expectedStudent.id}"

        composeTestRule.setContent {
            val viewModel = remember {
                SearchScreenViewModel(fakeRepository, FakeCrashReporter())
            }

            BruteTheme {
                SearchRoute(
                    navController = rememberNavController(),
                    viewModel = viewModel,
                    analyticsTracker = fakeAnalyticsTracker
                )
            }
        }

        composeTestRule
            .onNodeWithTag("search_input")
            .performTextInput("Aarav")

        testDispatcher.scheduler.advanceTimeBy(500)
        testDispatcher.scheduler.advanceUntilIdle()
        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag(studentTag)
            .assertIsDisplayed()
            .assertTextContains(
                expectedStudent.studentName.orEmpty().uppercase()
            )
    }

    @Test
    fun typingUnmatchedQuery_displaysNoResultFoundError() {
        fakeRepository.students = StudentFixtures.students
        val expectedError = "No result found"

        composeTestRule.setContent {
            val viewModel = remember {
                SearchScreenViewModel(fakeRepository, FakeCrashReporter())
            }

            BruteTheme {
                SearchRoute(
                    navController = rememberNavController(),
                    viewModel = viewModel,
                    analyticsTracker = fakeAnalyticsTracker
                )
            }
        }

        composeTestRule
            .onNodeWithTag("search_input")
            .performTextInput("Unknown")

        testDispatcher.scheduler.advanceTimeBy(500)
        testDispatcher.scheduler.advanceUntilIdle()
        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithText(expectedError)
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithTag("search_retry_button")
            .assertDoesNotExist()
    }

    @Test
    fun searchingStudents_onFailure_displaysError() {
        val errorMessage = "Something went wrong. Please try again."
        fakeRepository.exception = Exception("Network error")

        composeTestRule.setContent {
            val viewModel = remember {
                SearchScreenViewModel(fakeRepository, FakeCrashReporter())
            }

            BruteTheme {
                SearchRoute(
                    navController = rememberNavController(),
                    viewModel = viewModel,
                    analyticsTracker = fakeAnalyticsTracker
                )
            }
        }

        composeTestRule
            .onNodeWithTag("search_input")
            .performTextInput("Aarav")

        testDispatcher.scheduler.advanceTimeBy(500)
        testDispatcher.scheduler.advanceUntilIdle()
        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithText(errorMessage)
            .assertIsDisplayed()
    }

    @Test
    fun searchingStudents_displaysLoadingIndicator() {
        fakeRepository.delayMillis = 60_000L

        composeTestRule.setContent {
            val viewModel = remember {
                SearchScreenViewModel(fakeRepository, FakeCrashReporter())
            }

            BruteTheme {
                SearchRoute(
                    navController = rememberNavController(),
                    viewModel = viewModel,
                    analyticsTracker = fakeAnalyticsTracker
                )
            }
        }

        composeTestRule
            .onNodeWithTag("search_input")
            .performTextInput("Aarav")

        testDispatcher.scheduler.advanceTimeBy(500)
        testDispatcher.scheduler.runCurrent()
        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("search_loading_indicator")
            .assertIsDisplayed()
    }

    @Test
    fun clickingRetryButton_afterFailure_displaysSearchResults() {
        val expectedStudent = StudentFixtures.students.first()
        val studentTag = "search_student_${expectedStudent.id}"
        fakeRepository.exception = Exception("Network error")

        composeTestRule.setContent {
            val viewModel = remember {
                SearchScreenViewModel(fakeRepository, FakeCrashReporter())
            }

            BruteTheme {
                SearchRoute(
                    navController = rememberNavController(),
                    viewModel = viewModel,
                    analyticsTracker = fakeAnalyticsTracker
                )
            }
        }

        composeTestRule
            .onNodeWithTag("search_input")
            .performTextInput("Aarav")

        testDispatcher.scheduler.advanceTimeBy(500)
        testDispatcher.scheduler.advanceUntilIdle()
        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("search_retry_button")
            .assertIsDisplayed()

        fakeRepository.exception = null
        fakeRepository.students = StudentFixtures.students

        composeTestRule
            .onNodeWithTag("search_retry_button")
            .performClick()

        testDispatcher.scheduler.advanceUntilIdle()
        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag(studentTag)
            .assertIsDisplayed()
    }
}
