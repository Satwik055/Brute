package com.satwik.designsystem.brute_button

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.captureRoboImage
import com.ironclad.brute.designsystem.R
import com.ironclad.brute.core.designsystem.components.BruteButton
import com.ironclad.brute.core.designsystem.theme.BruteTheme
import com.satwik.designsystem.NoActionBarThemeRule
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Covers [BruteButton] layout at 200 dp and 360 dp with short and long labels.
 * The two icon-free baselines cover the default and most constrained layouts.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(
    sdk = [34],
    qualifiers = "w412dp-h915dp-port-mdpi"
)
class BruteButtonScreenshotTest {

    private val composeTestRule = createComposeRule()

    @get:Rule
    val ruleChain: RuleChain = RuleChain.outerRule(NoActionBarThemeRule()).around(composeTestRule)

    /**
     * Captures the labeled node after Compose settles. [width] constrains the parent
     * in dp while the device stays fixed. [stateName] forms part of the baseline
     * filename, so changing it also changes which image Roborazzi looks up.
     */
    private fun captureButton(
        width: Int,
        text: String,
        stateName: String,
        iconRes: Int? = R.drawable.ic_test
    ) {
        composeTestRule.setContent {
            BruteTheme {
                Box(Modifier.width(width.dp)) {
                    BruteButton(
                        text = text,
                        onClick = {},
                        iconRes = iconRes
                    )
                }
            }
        }

        composeTestRule.waitForIdle()
        val iconState = if (iconRes != null) "with_icon" else "without_icon"
        composeTestRule.onNodeWithText(text.ifEmpty { "-/-" })
            .captureRoboImage(
                filePath = "src/test/golden/components/button/$iconState/${width}dp_$stateName.png",
                roborazziOptions = RoborazziOptions(
                    compareOptions = RoborazziOptions.CompareOptions(
                        changeThreshold = 0.001f
                    )
                )
            )
    }

    @Test
    fun button_withoutIcon() {
        captureButton(
            width = 360,
            text = "Portal",
            stateName = "without_icon",
            iconRes = null
        )
    }

    @Test
    fun button_narrowWidthWithoutIcon() {
        captureButton(
            width = 200,
            text = "Portal",
            stateName = "narrow_without_icon",
            iconRes = null
        )
    }

    @Test
    fun button_longTextWithoutIcon() {
        captureButton(
            width = 360,
            text = "Open Student Admission Portal",
            stateName = "long_text_without_icon",
            iconRes = null
        )
    }

    @Test
    fun button_narrowWidthLongTextWithoutIcon() {
        captureButton(
            width = 200,
            text = "Open Student Admission Portal",
            stateName = "narrow_long_text_without_icon",
            iconRes = null
        )
    }

    @Test
    fun button_emptyTextWithoutIcon() {
        captureButton(
            width = 360,
            text = "",
            stateName = "empty_without_icon",
            iconRes = null
        )
    }

    @Test
    fun button_narrowWidthEmptyTextWithoutIcon() {
        captureButton(
            width = 200,
            text = "",
            stateName = "narrow_empty_without_icon",
            iconRes = null
        )
    }


    @Test
    fun button_withIcon() {
        captureButton(
            width = 360,
            text = "Portal",
            stateName = "default"
        )
    }

    @Test
    fun button_longText() {
        captureButton(
            width = 360,
            text = "Open Student Admission Portal",
            stateName = "long_text"
        )
    }

    @Test
    fun button_narrowWidth() {
        captureButton(
            width = 200,
            text = "Portal",
            stateName = "narrow"
        )
    }

    @Test
    fun button_narrowWidthLongText() {
        captureButton(
            width = 200,
            text = "Open Student Admission Portal",
            stateName = "narrow_long_text"
        )
    }
}
