package com.ironclad.brute.features.search.functionalTests

import androidx.compose.runtime.remember
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import androidx.navigation.compose.rememberNavController
import com.ironclad.brute.core.designsystem.theme.BruteTheme
import com.ironclad.brute.fake.FakeStudentRepository
import com.ironclad.brute.features.search.SearchRoute
import com.ironclad.brute.features.search.SearchScreenViewModel
import com.ironclad.brute.fixture.StudentFixtures
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SearchRouteIntegrationTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var fakeRepository: FakeStudentRepository

    @Before
    fun setup() {
        fakeRepository = FakeStudentRepository()
    }

    @Test
    fun typingQuery_displaysMatchingStudentsOnSearchScreen() {
        fakeRepository.students = StudentFixtures.students
        val expectedStudent = StudentFixtures.students.first()
        val studentTag = "search_student_${expectedStudent.id}"

        composeTestRule.setContent {
            val viewModel = remember {
                SearchScreenViewModel(fakeRepository)
            }

            BruteTheme {
                SearchRoute(
                    navController = rememberNavController(),
                    viewModel = viewModel
                )
            }
        }

        composeTestRule
            .onNodeWithTag("search_input")
            .performTextInput("Aarav")

        composeTestRule.waitUntil(timeoutMillis = 5000) {
            composeTestRule
                .onAllNodes(hasTestTag(studentTag))
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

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
                SearchScreenViewModel(fakeRepository)
            }

            BruteTheme {
                SearchRoute(
                    navController = rememberNavController(),
                    viewModel = viewModel
                )
            }
        }

        composeTestRule
            .onNodeWithTag("search_input")
            .performTextInput("Unknown")

        composeTestRule.waitUntil(timeoutMillis = 5000) {
            composeTestRule
                .onAllNodes(hasText(expectedError))
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

        composeTestRule
            .onNodeWithText(expectedError)
            .assertIsDisplayed()
    }

    @Test
    fun searchingStudents_onFailure_displaysError() {
        val errorMessage = "Network error"
        fakeRepository.exception = Exception(errorMessage)

        composeTestRule.setContent {
            val viewModel = remember {
                SearchScreenViewModel(fakeRepository)
            }

            BruteTheme {
                SearchRoute(
                    navController = rememberNavController(),
                    viewModel = viewModel
                )
            }
        }

        composeTestRule
            .onNodeWithTag("search_input")
            .performTextInput("Aarav")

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
    fun searchingStudents_displaysLoadingIndicator() {
        fakeRepository.delayMillis = 60_000L

        composeTestRule.setContent {
            val viewModel = remember {
                SearchScreenViewModel(fakeRepository)
            }

            BruteTheme {
                SearchRoute(
                    navController = rememberNavController(),
                    viewModel = viewModel
                )
            }
        }

        composeTestRule
            .onNodeWithTag("search_input")
            .performTextInput("Aarav")

        composeTestRule.waitUntil(timeoutMillis = 5000) {
            composeTestRule
                .onAllNodes(hasTestTag("search_loading_indicator"))
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

        composeTestRule
            .onNodeWithTag("search_loading_indicator")
            .assertIsDisplayed()
    }
}
