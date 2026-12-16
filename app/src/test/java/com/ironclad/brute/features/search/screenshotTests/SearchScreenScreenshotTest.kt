package com.ironclad.brute.features.search.screenshotTests

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.navigation.compose.rememberNavController
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.captureRoboImage
import com.ironclad.brute.core.designsystem.theme.BruteTheme
import com.ironclad.brute.features.search.SearchResultState
import com.ironclad.brute.features.search.SearchScreen
import com.ironclad.brute.support.fixture.StudentFixtures
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34])
class SearchScreenScreenshotTest(
    private val width: Int,
    private val height: Int,
) {

    @get:Rule
    val composeTestRule = createComposeRule()

    companion object {

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(
            name = "{0}x{1}",
        )
        fun screenSizes(): List<Array<Int>> = listOf(
            arrayOf(320, 640),
            arrayOf(360, 800),
            arrayOf(412, 915),
            arrayOf(600, 960),
            arrayOf(800, 1280),
        )
    }

    @Before
    fun setup() {
        RuntimeEnvironment.setQualifiers(
            "w${width}dp-h${height}dp-port-mdpi",
        )
    }

    private fun captureScreen(
        searchText: String,
        state: SearchResultState,
        stateName: String,
    ) {
        if (state.isLoading) {
            composeTestRule.mainClock.autoAdvance = false
        }

        composeTestRule.setContent {
            BruteTheme {
                SearchScreen(
                    navController = rememberNavController(),
                    state = state,
                    searchText = searchText,
                    onSearchTextChange = {},
                    autoFocus = false,
                )
            }
        }

        if (state.isLoading) {
            composeTestRule.mainClock.advanceTimeBy(500L)
        }

        composeTestRule.waitForIdle()

        composeTestRule.onRoot().captureRoboImage(
            filePath = "src/test/java/com/ironclad/brute/features/search/screenshotTests/golden/$stateName/${width}x$height.png",
            roborazziOptions = RoborazziOptions(
                compareOptions = RoborazziOptions.CompareOptions(
                    changeThreshold = 0.001f, // 0.1% tolerance
                ),
            ),
        )
    }

    @Test
    fun searchScreen_initial() {
        captureScreen(
            searchText = "",
            state = SearchResultState(),
            stateName = "initial",
        )
    }

    @Test
    fun searchScreen_shortListSuccess() {
        captureScreen(
            searchText = "Aarav",
            state = SearchResultState(
                student = StudentFixtures.students,
            ),
            stateName = "short_list_success",
        )
    }

    @Test
    fun searchScreen_longListSuccess() {
        captureScreen(
            searchText = "a",
            state = SearchResultState(
                student = StudentFixtures.manyStudents,
            ),
            stateName = "long_list_success",
        )
    }

    @Test
    fun searchScreen_loading() {
        captureScreen(
            searchText = "Aarav",
            state = SearchResultState(isLoading = true),
            stateName = "loading",
        )
    }

    @Test
    fun searchScreen_error() {
        captureScreen(
            searchText = "Unknown",
            state = SearchResultState(
                error = "No result found",
            ),
            stateName = "error",
        )
    }

    @Test
    fun searchScreen_retryableError() {
        captureScreen(
            searchText = "Aarav",
            state = SearchResultState(
                error = "No internet connection",
                canRetry = true,
            ),
            stateName = "retryable_error",
        )
    }
}
