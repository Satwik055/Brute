package com.satwik.designsystem.components.brute_list_item.functionalTests

import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.ironclad.brute.core.designsystem.components.BruteListItem
import com.ironclad.brute.core.designsystem.theme.BruteTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals

/** Checks click callback delivery on the row. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BruteListItemFunctionalTest {
    @get:Rule
    val compose = createComposeRule()

    private var clicks = 0
    private val row get() = compose.onNodeWithTag("student")

    private fun renderListItem(name: String = "Aarav Sharma", roll: String = "001/23") {
        compose.setContent {
            BruteTheme {
                BruteListItem(
                    modifier = Modifier.testTag("student"),
                    name = name,
                    roll = roll,
                    onClick = { clicks++ }
                )
            }
        }
    }

    private fun assertClicks(expected: Int) {
        compose.runOnIdle { assertEquals(expected, clicks) }
    }

    @Test
    fun listItem_singleClickInvokesCallback() {
        renderListItem()
        row.performClick()
        assertClicks(1)
    }

    @Test
    fun listItem_multipleClicksInvokeCallback() {
        renderListItem()
        repeat(3) { row.performClick() }
        assertClicks(3)
    }
}
