package com.satwik.designsystem.functionalTests

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import brute.designsystem.generated.resources.Res
import brute.designsystem.generated.resources.ic_test
import com.ironclad.brute.designsystem.components.BruteButton
import com.ironclad.brute.designsystem.theme.BruteTheme
import kotlin.test.Test
import kotlin.test.assertEquals

/** Shared functional UI scenarios for [BruteButton] across Android and iOS test runners. */
abstract class BruteButtonFunctionalScenarios : UiTestRunner {

    @Test
    fun button_withIconInvokesCallback() = runUiTest {
        var clickCount = 0

        setContent {
            BruteTheme {
                BruteButton(
                    text = "Portal",
                    onClick = { clickCount++ },
                    iconRes = Res.drawable.ic_test,
                )
            }
        }

        onNodeWithText("Portal").performClick()

        runOnIdle {
            assertEquals(1, clickCount)
        }
    }

    @Test
    fun button_noClickDoesNotInvokeCallback() = runUiTest {
        var clickCount = 0

        setContent {
            BruteTheme {
                BruteButton(
                    text = "Portal",
                    onClick = { clickCount++ },
                    iconRes = null,
                )
            }
        }

        runOnIdle {
            assertEquals(0, clickCount)
        }
    }

    @Test
    fun button_singleClickInvokesCallback() = runUiTest {
        var clickCount = 0

        setContent {
            BruteTheme {
                BruteButton(
                    text = "Portal",
                    onClick = { clickCount++ },
                )
            }
        }

        onNodeWithText("Portal").performClick()

        runOnIdle {
            assertEquals(1, clickCount)
        }
    }

    @Test
    fun button_multipleClicksInvokeCallback() = runUiTest {
        var clickCount = 0

        setContent {
            BruteTheme {
                BruteButton(
                    text = "Portal",
                    onClick = { clickCount++ },
                )
            }
        }

        repeat(3) {
            onNodeWithText("Portal").performClick()
        }

        runOnIdle {
            assertEquals(3, clickCount)
        }
    }

    @Test
    fun button_displaysProvidedText() = runUiTest {
        setContent {
            BruteTheme {
                BruteButton(
                    text = "Open Portal",
                    onClick = {},
                )
            }
        }

        onNodeWithText("Open Portal").assertIsDisplayed()
    }
}
