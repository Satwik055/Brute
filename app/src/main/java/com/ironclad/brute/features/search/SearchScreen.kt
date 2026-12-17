package com.ironclad.brute.features.search

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.ironclad.brute.core.analytics.AnalyticsConstants
import com.ironclad.brute.core.analytics.AnalyticsTracker
import com.ironclad.brute.core.analytics.FirebaseAnalyticsTracker
import com.ironclad.brute.core.designsystem.components.BruteButton
import com.ironclad.brute.core.designsystem.components.BruteSearchView
import com.ironclad.brute.core.designsystem.theme.Black
import com.ironclad.brute.core.designsystem.theme.BruteTheme
import com.ironclad.brute.core.designsystem.theme.fontFamily
import com.ironclad.brute.data.students.domain.model.Student

@Composable
fun SearchRoute(
    modifier: Modifier = Modifier,
    navController: NavController,
    viewModel: SearchScreenViewModel = viewModel(),
    analyticsTracker: AnalyticsTracker? = null
) {
    val state = viewModel.searchResultState.value
    val searchText by viewModel.searchText.collectAsState()
    val context = LocalContext.current
    val tracker = analyticsTracker ?: remember(context) { FirebaseAnalyticsTracker(context) }
    var lastLoggedSearchId by rememberSaveable { mutableLongStateOf(0L) }

    LaunchedEffect(state.completedSearchId) {
        if (state.completedSearchId > lastLoggedSearchId) {
            lastLoggedSearchId = state.completedSearchId
            val bucket = AnalyticsConstants.resultCountBucket(state.student.size)
            tracker.logStudentSearchCompleted(bucket)
        }
    }

    SearchScreen(
        modifier = modifier,
        navController = navController,
        state = state,
        searchText = searchText,
        onSearchTextChange = viewModel::onSearchTextChange,
        onRetry = viewModel::retry
    )
}

@Composable
fun SearchScreen(
    modifier: Modifier = Modifier,
    navController: NavController,
    state: SearchResultState,
    searchText: String,
    onSearchTextChange: (String) -> Unit,
    onRetry: () -> Unit = {},
    autoFocus: Boolean = true
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Black)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(
                        WindowInsetsSides.Top + WindowInsetsSides.Horizontal
                    )
                )
        ) {
            BruteSearchView(
                modifier = Modifier.testTag("search_input"),
                value = searchText,
                onValueChange = onSearchTextChange,
                hint = "Search students",
                autoFocus = autoFocus
            )
            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    state.isLoading -> CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .windowInsetsPadding(
                                WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom)
                            )
                            .testTag("search_loading_indicator")
                    )

                    state.error.isNotEmpty() -> Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier
                            .align(Alignment.Center)
                            .windowInsetsPadding(
                                WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom)
                            )
                            .padding(horizontal = 16.dp)
                    ) {
                        Text(
                            text = state.error,
                            color = Color.Red,
                            fontFamily = fontFamily,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                        if (state.canRetry) {
                            BruteButton(
                                text = "RETRY",
                                onClick = onRetry,
                                modifier = Modifier
                                    .height(50.dp)
                                    .widthIn(max = 140.dp)
                                    .testTag("search_retry_button")
                            )
                        }
                    }

                    state.student.isNotEmpty() -> SearchResultsSection(
                        searchResult = state.student,
                        navController = navController
                    )
                }
            }
        }
    }
}

@Preview(name = "Search - Initial")
@Composable
private fun SearchScreenInitialPreview() {
    BruteTheme {
        SearchScreen(
            navController = rememberNavController(),
            state = SearchResultState(),
            searchText = "",
            onSearchTextChange = {},
            autoFocus = false
        )
    }
}

@Preview(name = "Search - Results")
@Composable
private fun SearchScreenResultsPreview() {
    BruteTheme {
        SearchScreen(
            navController = rememberNavController(),
            state = SearchResultState(
                student = listOf(
                    Student(id = 1, studentName = "Aarav Sharma", roll = "101"),
                    Student(id = 2, studentName = "Rahul Kumar", roll = "102"),
                    Student(id = 3, studentName = "Priya Singh", roll = "103")
                )
            ),
            searchText = "a",
            onSearchTextChange = {},
            autoFocus = false
        )
    }
}

@Preview(name = "Search - Loading")
@Composable
private fun SearchScreenLoadingPreview() {
    BruteTheme {
        SearchScreen(
            navController = rememberNavController(),
            state = SearchResultState(isLoading = true),
            searchText = "Aarav",
            onSearchTextChange = {},
            autoFocus = false
        )
    }
}

@Preview(name = "Search - No Results")
@Composable
private fun SearchScreenNoResultsPreview() {
    BruteTheme {
        SearchScreen(
            navController = rememberNavController(),
            state = SearchResultState(
                error = "No result found",
                canRetry = false
            ),
            searchText = "Unknown",
            onSearchTextChange = {},
            autoFocus = false
        )
    }
}

@Preview(name = "Search - Retryable Error")
@Composable
private fun SearchScreenRetryableErrorPreview() {
    BruteTheme {
        SearchScreen(
            navController = rememberNavController(),
            state = SearchResultState(
                error = "No internet connection",
                canRetry = true
            ),
            searchText = "Aarav",
            onSearchTextChange = {},
            autoFocus = false
        )
    }
}
