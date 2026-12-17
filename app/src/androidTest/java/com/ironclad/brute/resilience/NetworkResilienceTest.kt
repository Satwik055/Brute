
package com.ironclad.brute.resilience

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.ironclad.brute.core.main.MainActivity
import com.ironclad.brute.core.utils.Constants
import java.net.InetSocketAddress
import java.net.Socket
import java.net.URI
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NetworkResilienceTest {

    @get:Rule
    val composeTestRule = createEmptyComposeRule()

    private fun executeShellCommand(command: String) {
        val automation = InstrumentationRegistry
            .getInstrumentation().uiAutomation

        automation.executeShellCommand(command).use {
            android.os.ParcelFileDescriptor
                .AutoCloseInputStream(it).use { stream ->
                    val buffer = ByteArray(1024)
                    while (stream.read(buffer) != -1) {
                        // Drain command output so the shell process completes cleanly.
                    }
                }
        }
    }

    private fun disableNetwork() {
        executeShellCommand("svc wifi disable")
        executeShellCommand("svc data disable")
    }

    private fun enableNetwork() {
        executeShellCommand("svc wifi enable")
        executeShellCommand("svc data enable")
    }

    private fun waitForNetwork(timeoutMillis: Long = 30_000) {
        val uri = URI(Constants.STUDENT_SERVICE_BASE_URL)
        val port = if (uri.port != -1) {
            uri.port
        } else if (uri.scheme == "https") {
            443
        } else {
            80
        }
        val deadline = System.currentTimeMillis() + timeoutMillis

        while (System.currentTimeMillis() < deadline) {
            val connected = try {
                Socket().use { socket ->
                    socket.connect(InetSocketAddress(uri.host, port), 1500)
                }
                true
            } catch (_: Exception) {
                false
            }
            if (connected) return
            Thread.sleep(500)
        }
        throw AssertionError("Network did not recover within $timeoutMillis ms")
    }

    @After
    fun restoreNetwork() {
        enableNetwork()
    }

    @Test
    fun launchingOffline_displaysError() {
        disableNetwork()

        ActivityScenario.launch(MainActivity::class.java).use {
            composeTestRule.waitUntil(timeoutMillis = 60_000) {
                composeTestRule
                    .onAllNodesWithTag("home_error_message")
                    .fetchSemanticsNodes().isNotEmpty()
            }

            composeTestRule
                .onNodeWithTag("home_error_message")
                .assertIsDisplayed()

            composeTestRule
                .onNodeWithTag("home_loading_indicator")
                .assertDoesNotExist()
        }
    }

    @Test
    fun restoringNetwork_relaunchDisplaysStudentList() {
        disableNetwork()

        ActivityScenario.launch(MainActivity::class.java).use {
            composeTestRule.waitUntil(timeoutMillis = 60_000) {
                composeTestRule
                    .onAllNodesWithTag("home_error_message")
                    .fetchSemanticsNodes().isNotEmpty()
            }
        }

        enableNetwork()
        waitForNetwork()

        ActivityScenario.launch(MainActivity::class.java).use {
            composeTestRule.waitUntil(timeoutMillis = 60_000) {
                composeTestRule
                    .onAllNodesWithTag("home_student_list")
                    .fetchSemanticsNodes().isNotEmpty()
            }

            composeTestRule
                .onNodeWithTag("home_student_list")
                .assertIsDisplayed()
        }
    }

    @Test
    fun restoringNetwork_clickingRetryDisplaysStudentList() {
        disableNetwork()

        ActivityScenario.launch(MainActivity::class.java).use {
            composeTestRule.waitUntil(timeoutMillis = 60_000) {
                composeTestRule
                    .onAllNodesWithTag("home_retry_button")
                    .fetchSemanticsNodes().isNotEmpty()
            }

            enableNetwork()
            waitForNetwork()

            composeTestRule
                .onNodeWithTag("home_retry_button")
                .performClick()

            composeTestRule.waitUntil(timeoutMillis = 60_000) {
                composeTestRule
                    .onAllNodesWithTag("home_student_list")
                    .fetchSemanticsNodes().isNotEmpty()
            }

            composeTestRule
                .onNodeWithTag("home_student_list")
                .assertIsDisplayed()
        }
    }
}
