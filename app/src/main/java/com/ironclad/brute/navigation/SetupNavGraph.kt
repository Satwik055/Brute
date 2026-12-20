package com.ironclad.brute.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.ironclad.brute.core.analytics.AnalyticsConstants
import com.ironclad.brute.core.logging.CrashReporter
import com.ironclad.brute.core.logging.FirebaseCrashReporter
import com.ironclad.brute.di.AppContainer
import com.ironclad.brute.features.detail.DetailRoute
import com.ironclad.brute.features.detail.DetailViewModelFactory
import com.ironclad.brute.features.home.HomeRoute
import com.ironclad.brute.features.home.HomeViewModelFactory
import com.ironclad.brute.features.search.SearchRoute
import com.ironclad.brute.features.search.SearchViewModelFactory
import kotlinx.serialization.Serializable

@Composable
fun SetupNavGraph(crashReporter: CrashReporter = remember { FirebaseCrashReporter() }) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = ScreenHome
    ) {
        composable<ScreenHome> {
            LaunchedEffect(Unit) {
                crashReporter.setCustomKey("current_screen", "home")
                crashReporter.log("Opened HomeScreen")
            }
            val factory = HomeViewModelFactory(AppContainer.studentRepository)

            HomeRoute(navController = navController, homeViewModel = viewModel(factory = factory))
        }
        composable<ScreenSearch> {
            LaunchedEffect(Unit) {
                crashReporter.setCustomKey("current_screen", "search")
                crashReporter.log("Opened SearchScreen")
            }
            val factory = SearchViewModelFactory(AppContainer.studentRepository)
            SearchRoute(navController = navController, viewModel = viewModel(factory = factory))
        }
        composable<ScreenDetail> {
            val args = it.toRoute<ScreenDetail>()
            LaunchedEffect(args.id) {
                crashReporter.setCustomKey("current_screen", "detail")
                crashReporter.setCustomKey("student_id", args.id.toString())
                crashReporter.log("Opened DetailScreen (id=${args.id})")
            }
            val factory = DetailViewModelFactory(AppContainer.studentRepository)
            DetailRoute(
                id = args.id,
                source = args.source,
                viewModel = viewModel(factory = factory)
            )
        }
    }
}

@Serializable
object ScreenHome

@Serializable
object ScreenSearch

@Serializable
data class ScreenDetail(val id: Int, val source: String = AnalyticsConstants.SOURCE_UNKNOWN)
