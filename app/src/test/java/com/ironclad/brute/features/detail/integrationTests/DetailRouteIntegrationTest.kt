package com.ironclad.brute.features.detail.integrationTests

import androidx.compose.runtime.remember
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.ironclad.brute.core.designsystem.theme.BruteTheme
import com.ironclad.brute.features.detail.DetailRoute
import com.ironclad.brute.features.detail.DetailScreenViewModel
import com.ironclad.brute.support.fake.FakeAnalyticsTracker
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
class DetailRouteIntegrationTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var fakeRepository: FakeStudentRepository
    private val fakeAnalyticsTracker = FakeAnalyticsTracker()

    @Before
    fun setup() {
        fakeRepository = FakeStudentRepository()
    }

    @Test
    fun fetchingStudent_displaysStudentDetailsOnScreen() {
        val expectedStudent = StudentFixtures.normalDetailStudent
        fakeRepository.students = listOf(expectedStudent)
        val expectedName = expectedStudent.studentName.orEmpty().uppercase()

        composeTestRule.setContent {
            val viewModel = remember {
                DetailScreenViewModel(fakeRepository, FakeCrashReporter())
            }

            BruteTheme {
                DetailRoute(
                    id = expectedStudent.id,
                    viewModel = viewModel,
                    analyticsTracker = fakeAnalyticsTracker
                )
            }
        }

        composeTestRule.waitUntil(timeoutMillis = 5000) {
            composeTestRule
                .onAllNodes(hasText(expectedName))
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

        composeTestRule
            .onNodeWithText(expectedName)
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Roll: ${expectedStudent.roll}")
            .assertIsDisplayed()
    }

    @Test
    fun fetchingStudent_onFailure_displaysError() {
        val errorMessage = "Something went wrong. Please try again."
        fakeRepository.exception = Exception("Network error")

        composeTestRule.setContent {
            val viewModel = remember {
                DetailScreenViewModel(fakeRepository, FakeCrashReporter())
            }

            BruteTheme {
                DetailRoute(
                    id = 1,
                    viewModel = viewModel,
                    analyticsTracker = fakeAnalyticsTracker
                )
            }
        }

        composeTestRule.waitUntil(timeoutMillis = 5000) {
            composeTestRule
                .onAllNodes(hasText(errorMessage))
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

        composeTestRule
            .onNodeWithText(errorMessage)
            .assertIsDisplayed()
    }

    @Test
    fun fetchingStudent_displaysLoadingIndicator() {
        fakeRepository.delayMillis = 60_000L

        composeTestRule.setContent {
            val viewModel = remember {
                DetailScreenViewModel(fakeRepository, FakeCrashReporter())
            }

            BruteTheme {
                DetailRoute(
                    id = 1,
                    viewModel = viewModel,
                    analyticsTracker = fakeAnalyticsTracker
                )
            }
        }

        composeTestRule
            .onNodeWithTag("detail_loading_indicator")
            .assertIsDisplayed()
    }

    @Test
    fun clickingRetryButton_afterFailure_displaysStudentDetails() {
        val expectedStudent = StudentFixtures.normalDetailStudent
        val expectedName = expectedStudent.studentName.orEmpty().uppercase()
        fakeRepository.exception = Exception("Network error")

        composeTestRule.setContent {
            val viewModel = remember {
                DetailScreenViewModel(fakeRepository, FakeCrashReporter())
            }

            BruteTheme {
                DetailRoute(
                    id = expectedStudent.id,
                    viewModel = viewModel,
                    analyticsTracker = fakeAnalyticsTracker
                )
            }
        }

        composeTestRule.waitUntil(timeoutMillis = 5000) {
            composeTestRule
                .onAllNodes(hasTestTag("detail_retry_button"))
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

        fakeRepository.exception = null
        fakeRepository.students = listOf(expectedStudent)

        composeTestRule
            .onNodeWithTag("detail_retry_button")
            .performClick()

        composeTestRule.waitUntil(timeoutMillis = 5000) {
            composeTestRule
                .onAllNodes(hasText(expectedName))
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

        composeTestRule
            .onNodeWithText(expectedName)
            .assertIsDisplayed()
    }
}
