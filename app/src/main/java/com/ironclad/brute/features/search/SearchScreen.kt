package com.ironclad.brute.features.search

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.ironclad.brute.core.designsystem.components.BruteSearchView
import com.ironclad.brute.core.designsystem.theme.Black

@Composable
fun SearchRoute(
    modifier: Modifier = Modifier,
    navController: NavController,
    viewModel: SearchScreenViewModel = viewModel()
) {
    val state = viewModel.searchResultState.value
    val searchText by viewModel.searchText.collectAsState()

    SearchScreen(
        modifier = modifier,
        navController = navController,
        state = state,
        searchText = searchText,
        onSearchTextChange = viewModel::onSearchTextChange
    )
}

@Composable
fun SearchScreen(
    modifier: Modifier = Modifier,
    navController: NavController,
    state: SearchResultState,
    searchText: String,
    onSearchTextChange: (String) -> Unit,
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

                    state.error.isNotEmpty() -> Text(
                        text = state.error,
                        color = Color.Red,
                        modifier = Modifier.align(Alignment.Center)
                    )

                    state.student.isNotEmpty() -> SearchResultsSection(
                        searchResult = state.student,
                        navController = navController
                    )
                }
            }
        }
    }
}
