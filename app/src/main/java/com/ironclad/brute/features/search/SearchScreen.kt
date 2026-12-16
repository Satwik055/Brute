package com.ironclad.brute.features.search

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.ironclad.brute.core.analytics.AnalyticsConstants
import com.ironclad.brute.core.analytics.AnalyticsTracker
import com.ironclad.brute.core.analytics.FirebaseAnalyticsTracker
import com.ironclad.brute.core.designsystem.components.BruteButton
import com.ironclad.brute.core.designsystem.components.BruteSearchView
import com.ironclad.brute.core.designsystem.theme.Black
import com.ironclad.brute.core.designsystem.theme.fontFamily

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
        Column(modifier = Modifier.fillMaxSize()) {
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
                            .testTag("search_loading_indicator")
                    )

                    state.error.isNotEmpty() -> Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier
                            .align(Alignment.Center)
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
                                    .widthIn(max = 200.dp)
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
