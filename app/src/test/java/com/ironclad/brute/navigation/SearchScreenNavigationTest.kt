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
import com.ironclad.brute.feature.search.SearchResultState
import com.ironclad.brute.feature.search.SearchScreen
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
class SearchScreenNavigationTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var navController: TestNavHostController

    @Before
    fun setup() {
        composeTestRule.setContent {
            navController = TestNavHostController(LocalContext.current)
            navController.navigatorProvider.addNavigator(ComposeNavigator())

            BruteTheme {
                NavHost(
                    navController = navController,
                    startDestination = ScreenSearch
                ) {
                    composable<ScreenSearch> {
                        SearchScreen(
                            state = SearchResultState(
                                student = StudentFixtures.students
                            ),
                            searchText = "Aarav",
                            onSearchTextChange = {},
                            onStudentClick = { id ->
                                navController.navigate(
                                    ScreenDetail(id = id, source = "search")
                                )
                            },
                            autoFocus = false
                        )
                    }

                    composable<ScreenDetail> { }
                }
            }
        }
    }

    @Test
    fun clickingStudent_navigatesToDetails() {
        composeTestRule
            .onNodeWithTag("search_student_1")
            .performClick()

        composeTestRule.runOnIdle {
            assertTrue(
                navController.currentDestination
                    ?.hasRoute<ScreenDetail>() == true
            )
        }
    }

    @Test
    fun clickingStudent_passesCorrectStudentId() {
        val expectedStudentId = 2

        composeTestRule
            .onNodeWithTag("search_student_$expectedStudentId")
            .performClick()

        composeTestRule.runOnIdle {
            val route = navController
                .currentBackStackEntry!!
                .toRoute<ScreenDetail>()

            assertEquals(expectedStudentId, route.id)
        }
    }
}
