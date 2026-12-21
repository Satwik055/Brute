package com.satwik.designsystem.functionalTests

import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.ironclad.brute.designsystem.components.BruteListItem
import com.ironclad.brute.designsystem.theme.BruteTheme
import kotlin.test.Test
import kotlin.test.assertEquals

/** Shared functional UI scenarios for [BruteListItem] across Android and iOS test runners. */
abstract class BruteListItemFunctionalScenarios : UiTestRunner {

    @Test
    fun listItem_singleClickInvokesCallback() = runUiTest {
        var clicks = 0

        setContent {
            BruteTheme {
                BruteListItem(
                    modifier = Modifier.testTag("student"),
                    name = "Aarav Sharma",
                    roll = "001/23",
                    onClick = { clicks++ },
                )
            }
        }

        onNodeWithTag("student").performClick()
        runOnIdle { assertEquals(1, clicks) }
    }

    @Test
    fun listItem_multipleClicksInvokeCallback() = runUiTest {
        var clicks = 0

        setContent {
            BruteTheme {
                BruteListItem(
                    modifier = Modifier.testTag("student"),
                    name = "Aarav Sharma",
                    roll = "001/23",
                    onClick = { clicks++ },
                )
            }
        }

        repeat(3) { onNodeWithTag("student").performClick() }
        runOnIdle { assertEquals(3, clicks) }
    }
}
