package com.satwik.designsystem.screenshotTests

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import brute.designsystem.generated.resources.Res
import brute.designsystem.generated.resources.ic_test
import com.ironclad.brute.designsystem.components.BruteButton
import com.ironclad.brute.designsystem.theme.BruteTheme
import org.jetbrains.compose.resources.DrawableResource
import kotlin.test.Test

/** Shared screenshot scenarios for [BruteButton] across Android and iOS test runners. */
abstract class BruteButtonScreenshotScenarios : ScreenshotCapture {

    private fun captureButton(
        width: Int,
        text: String,
        stateName: String,
        iconRes: DrawableResource? = Res.drawable.ic_test,
    ) {
        val iconState = if (iconRes != null) "with_icon" else "without_icon"
        captureScreenshot(
            relativePath = "brute_button/$iconState/${width}dp_$stateName.png",
            target = { onNodeWithText(text.ifEmpty { "-/-" }) },
        ) {
            BruteTheme {
                Box(Modifier.width(width.dp)) {
                    BruteButton(
                        text = text,
                        onClick = {},
                        iconRes = iconRes,
                    )
                }
            }
        }
    }

    @Test
    fun button_withoutIcon() {
        captureButton(
            width = 360,
            text = "Portal",
            stateName = "without_icon",
            iconRes = null,
        )
    }

    @Test
    fun button_narrowWidthWithoutIcon() {
        captureButton(
            width = 200,
            text = "Portal",
            stateName = "narrow_without_icon",
            iconRes = null,
        )
    }

    @Test
    fun button_longTextWithoutIcon() {
        captureButton(
            width = 360,
            text = "Open Student Admission Portal",
            stateName = "long_text_without_icon",
            iconRes = null,
        )
    }

    @Test
    fun button_narrowWidthLongTextWithoutIcon() {
        captureButton(
            width = 200,
            text = "Open Student Admission Portal",
            stateName = "narrow_long_text_without_icon",
            iconRes = null,
        )
    }

    @Test
    fun button_emptyTextWithoutIcon() {
        captureButton(
            width = 360,
            text = "",
            stateName = "empty_without_icon",
            iconRes = null,
        )
    }

    @Test
    fun button_narrowWidthEmptyTextWithoutIcon() {
        captureButton(
            width = 200,
            text = "",
            stateName = "narrow_empty_without_icon",
            iconRes = null,
        )
    }

    @Test
    fun button_withIcon() {
        captureButton(
            width = 360,
            text = "Portal",
            stateName = "default",
        )
    }

    @Test
    fun button_longText() {
        captureButton(
            width = 360,
            text = "Open Student Admission Portal",
            stateName = "long_text",
        )
    }

    @Test
    fun button_narrowWidth() {
        captureButton(
            width = 200,
            text = "Portal",
            stateName = "narrow",
        )
    }

    @Test
    fun button_narrowWidthLongText() {
        captureButton(
            width = 200,
            text = "Open Student Admission Portal",
            stateName = "narrow_long_text",
        )
    }
}
