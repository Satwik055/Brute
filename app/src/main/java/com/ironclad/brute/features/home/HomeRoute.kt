package com.ironclad.brute.features.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.ironclad.brute.core.designsystem.components.BruteButton
import com.ironclad.brute.core.designsystem.components.BruteSearchbar
import com.ironclad.brute.core.designsystem.theme.Black
import com.ironclad.brute.core.designsystem.theme.fontFamily
import com.ironclad.brute.core.main.ScreenDetail
import com.ironclad.brute.core.main.ScreenSearch
import com.ironclad.brute.features.home.sections.AllStudentSection


@Composable
fun HomeRoute(
    modifier: Modifier = Modifier,
    navController: NavController,
    homeViewModel: HomeViewModel = viewModel()
) {
    val state = homeViewModel.allStudentState.value

    HomeScreen(
        modifier = modifier,
        navController = navController,
        state = state,
        onRetry = homeViewModel::retry
    )
}


@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    navController: NavController,
    state: AllStudentState,
    onRetry: () -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Black)
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
            )
            .padding(start = 16.dp, top = 16.dp, end = 16.dp)
    ) {
        Text(
            text = "Brute.",
            fontFamily = fontFamily,
            fontSize = 31.sp,
            color = Color.White,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(28.dp))

        BruteSearchbar(
            hint = "Search",
            modifier = Modifier.testTag("home_search_bar"),
            onClick = {
                navController.navigate(ScreenSearch)
            }
        )

        Spacer(modifier = Modifier.height(40.dp))

        when {
            // Loading state
            state.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .windowInsetsPadding(WindowInsets.navigationBars),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.testTag("home_loading_indicator")
                    )
                }
            }


            // Error state
            state.error.isNotEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .windowInsetsPadding(WindowInsets.navigationBars),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = state.error,
                            color = Color.Red,
                            fontFamily = fontFamily,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.testTag("home_error_message")
                        )
                        BruteButton(
                            text = "RETRY",
                            onClick = onRetry,
                            modifier = Modifier
                                .height(50.dp)
                                .widthIn(max = 140.dp)
                                .testTag("home_retry_button")
                        )
                    }
                }
            }

            // Empty state
            state.student.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .windowInsetsPadding(WindowInsets.navigationBars),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No students found",
                        color = Color.White
                    )
                }
            }

            // Success state
            else -> {
                AllStudentSection(
                    allStudents = state.student,
                    navController = navController,
                    modifier = Modifier.weight(
                        1f,
                        fill = false
                    )
                )
            }
        }
    }
}