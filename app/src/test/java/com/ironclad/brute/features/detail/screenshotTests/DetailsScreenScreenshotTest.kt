package com.ironclad.brute.features.detail.screenshotTests

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.navigation.compose.rememberNavController
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.captureRoboImage
import com.ironclad.brute.core.designsystem.theme.BruteTheme
import com.ironclad.brute.features.detail.DetailScreen
import com.ironclad.brute.features.detail.DetailScreenState
import com.ironclad.brute.fixture.StudentFixtures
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
class DetailsScreenScreenshotTest(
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
        state: DetailScreenState,
        stateName: String,
    ) {
        if (state.isLoading) {
            composeTestRule.mainClock.autoAdvance = false
        }

        composeTestRule.setContent {
            BruteTheme {
                DetailScreen(
                    navController = rememberNavController(),
                    state = state,
                )
            }
        }

        if (state.isLoading) {
            composeTestRule.mainClock.advanceTimeBy(500L)
        }

        composeTestRule.waitForIdle()

        composeTestRule.onRoot().captureRoboImage(
            filePath = "src/test/java/com/ironclad/brute/features/detail/screenshotTests/golden/$stateName/${width}x$height.png",
            roborazziOptions = RoborazziOptions(
                compareOptions = RoborazziOptions.CompareOptions(
                    changeThreshold = 0.001f, // 0.1% tolerance
                ),
            ),
        )
    }

    @Test
    fun detailScreen_shortContentSuccess() {
        captureScreen(
            state = DetailScreenState(
                student = StudentFixtures.shortDetailStudent,
            ),
            stateName = "short_content_success",
        )
    }

    @Test
    fun detailScreen_normalContentSuccess() {
        captureScreen(
            state = DetailScreenState(
                student = StudentFixtures.normalDetailStudent,
            ),
            stateName = "normal_content_success",
        )
    }

    @Test
    fun detailScreen_longContentSuccess() {
        captureScreen(
            state = DetailScreenState(
                student = StudentFixtures.longDetailStudent,
            ),
            stateName = "long_content_success",
        )
    }

    @Test
    fun detailScreen_loading() {
        captureScreen(
            state = DetailScreenState(isLoading = true),
            stateName = "loading",
        )
    }

    @Test
    fun detailScreen_error() {
        captureScreen(
            state = DetailScreenState(
                error = "Failed to load student details",
            ),
            stateName = "error",
        )
    }
}
