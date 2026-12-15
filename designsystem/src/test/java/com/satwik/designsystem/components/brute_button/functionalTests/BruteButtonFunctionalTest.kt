package com.satwik.designsystem.components.brute_button.functionalTests

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.ironclad.brute.designsystem.R
import com.ironclad.brute.core.designsystem.components.BruteButton
import com.ironclad.brute.core.designsystem.theme.BruteTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.experimental.categories.Category
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Checks that [BruteButton] displays its label and invokes onClick once per click.
 * The zero-click case guards against callbacks during initial composition.
 * The icon case checks that clicking the labeled button still invokes the callback.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BruteButtonFunctionalTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun renderButton(
        text: String = "Portal",
        iconRes: Int? = null,
        onClick: () -> Unit = {}
    ) {
        composeTestRule.setContent {
            BruteTheme {
                BruteButton(
                    text = text,
                    onClick = onClick,
                    iconRes = iconRes
                )
            }
        }
    }

    @Test
    fun button_withIconInvokesCallback() {
        var clickCount = 0

        renderButton(
            iconRes = R.drawable.ic_test,
            onClick = { clickCount++ }
        )

        composeTestRule
            .onNodeWithText("Portal")
            .performClick()

        composeTestRule.runOnIdle {
            assertEquals(1, clickCount)
        }
    }

    @Test
    fun button_noClickDoesNotInvokeCallback() {

        var clickCount = 0

        renderButton(onClick = { clickCount++ })

        composeTestRule.runOnIdle {
            assertEquals(0, clickCount)
        }
    }

    @Test
    fun button_singleClickInvokesCallback() {

        var clickCount = 0

        renderButton(onClick = { clickCount++ })

        composeTestRule
            .onNodeWithText("Portal")
            .performClick()

        composeTestRule.runOnIdle {
            assertEquals(1, clickCount)
        }
    }

    @Test
    fun button_multipleClicksInvokeCallback() {

        var clickCount = 0

        renderButton(onClick = { clickCount++ })

        repeat(3) {
            composeTestRule
                .onNodeWithText("Portal")
                .performClick()
        }

        composeTestRule.runOnIdle {
            assertEquals(3, clickCount)
        }
    }

    @Test
    fun button_displaysProvidedText() {

        renderButton(text = "Open Portal")

        composeTestRule
            .onNodeWithText("Open Portal")
            .assertIsDisplayed()
    }
}
