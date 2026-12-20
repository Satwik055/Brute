package com.ironclad.brute.navigation

import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.testing.TestNavHostController
import androidx.navigation.toRoute
import com.ironclad.brute.core.designsystem.theme.BruteTheme
import com.ironclad.brute.feature.home.AllStudentState
import com.ironclad.brute.feature.home.HomeScreen
import com.ironclad.brute.support.fixture.StudentFixtures
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class HomeScreenNavigationTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var navController: TestNavHostController

    @Before
    fun setup() {
        composeTestRule.setContent {
            navController = TestNavHostController(
                LocalContext.current
            )

            navController.navigatorProvider.addNavigator(
                ComposeNavigator()
            )

            BruteTheme {
                NavHost(
                    navController = navController,
                    startDestination = ScreenHome
                ) {
                    composable<ScreenHome> {
                        HomeScreen(
                            state = AllStudentState(
                                student = StudentFixtures.students
                            ),
                            onStudentClick = { id ->
                                navController.navigate(
                                    ScreenDetail(id = id, source = "home")
                                )
                            },
                            onSearchBarClick = {
                                navController.navigate(ScreenSearch)
                            }
                        )
                    }

                    composable<ScreenSearch> { }

                    composable<ScreenDetail> { }
                }
            }
        }
    }

    @Test
    fun clickingSearchBar_navigatesToSearch() {
        // Act
        composeTestRule
            .onNodeWithTag("home_search_bar")
            .performClick()

        // Assert
        composeTestRule.runOnIdle {
            assertTrue(
                navController.currentDestination
                    ?.hasRoute<ScreenSearch>() == true
            )
        }
    }

    @Test
    fun clickingStudent_navigatesToDetails() {
        // Act
        composeTestRule
            .onNodeWithTag("home_student_1")
            .performClick()

        // Assert
        composeTestRule.runOnIdle {
            assertTrue(
                navController.currentDestination
                    ?.hasRoute<ScreenDetail>() == true
            )
        }
    }

    @Test
    fun clickingStudent_passesCorrectStudentId() {
        // Arrange
        val expectedStudentId = 2

        // Act
        composeTestRule
            .onNodeWithTag("home_student_$expectedStudentId")
            .performClick()

        // Assert
        composeTestRule.runOnIdle {
            val route = navController
                .currentBackStackEntry!!
                .toRoute<ScreenDetail>()

            assertEquals(expectedStudentId, route.id)
        }
    }
}
