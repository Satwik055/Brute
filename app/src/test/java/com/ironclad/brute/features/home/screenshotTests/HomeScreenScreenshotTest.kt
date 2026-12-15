package com.ironclad.brute.features.home.screenshotTests

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.navigation.compose.rememberNavController
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.captureRoboImage
import com.ironclad.brute.core.designsystem.theme.BruteTheme
import com.ironclad.brute.features.home.AllStudentState
import com.ironclad.brute.features.home.HomeScreen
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
class HomeScreenScreenshotTest(
    private val width: Int,
    private val height: Int
) {

    @get:Rule
    val composeTestRule = createComposeRule()

    companion object {

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(
            name = "{0}x{1}"
        )
        fun screenSizes(): List<Array<Int>> = listOf(
            arrayOf(320, 640),
            arrayOf(360, 800),
            arrayOf(412, 915),
            arrayOf(600, 960),
            arrayOf(800, 1280)
        )
    }

    @Before
    fun setup() {
        RuntimeEnvironment.setQualifiers(
            "w${width}dp-h${height}dp-port-mdpi"
        )
    }

    private fun captureScreen(
        state: AllStudentState,
        stateName: String
    ) {
        // Disable automatic animation advancement for loading
        if (state.isLoading) {
            composeTestRule.mainClock.autoAdvance = false
        }

        composeTestRule.setContent {
            BruteTheme {
                HomeScreen(
                    navController = rememberNavController(),
                    state = state
                )
            }
        }

        // Capture the loading animation at a fixed time
        if (state.isLoading) {
            composeTestRule.mainClock.advanceTimeBy(500L)
        }

        composeTestRule.waitForIdle()

        composeTestRule.onRoot().captureRoboImage(
            filePath = "src/test/java/com/ironclad/brute/features/home/screenshotTests/golden/$stateName/${width}x$height.png",            roborazziOptions = RoborazziOptions(
                compareOptions = RoborazziOptions.CompareOptions(
                    changeThreshold = 0.001f // 0.1% tolerance
                )
            )
        )
    }

    @Test
    fun homeScreen_shortListSuccess() {
        captureScreen(
            state = AllStudentState(
                student = StudentFixtures.students
            ),
            stateName = "short_list_success"
        )
    }

    @Test
    fun homeScreen_longListSuccess() {
        captureScreen(
            state = AllStudentState(
                student = StudentFixtures.manyStudents
            ),
            stateName = "long_list_success"
        )
    }

    @Test
    fun homeScreen_loading() {
        captureScreen(
            state = AllStudentState(isLoading = true),
            stateName = "loading"
        )
    }

    @Test
    fun homeScreen_empty() {
        captureScreen(
            state = AllStudentState(student = emptyList()),
            stateName = "empty"
        )
    }

    @Test
    fun homeScreen_error() {
        captureScreen(
            state = AllStudentState(
                error = "Failed to load students"
            ),
            stateName = "error"
        )
    }
}

