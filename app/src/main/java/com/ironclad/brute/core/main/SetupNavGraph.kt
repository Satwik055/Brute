package com.ironclad.brute.core.main

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.ironclad.brute.core.analytics.AnalyticsConstants
import com.ironclad.brute.core.logging.CrashReporter
import com.ironclad.brute.core.logging.FirebaseCrashReporter
import com.ironclad.brute.features.detail.DetailRoute
import com.ironclad.brute.features.home.HomeRoute
import com.ironclad.brute.features.search.SearchRoute
import kotlinx.serialization.Serializable


@Composable
fun SetupNavGraph(
    crashReporter: CrashReporter = remember { FirebaseCrashReporter() }
) {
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
            HomeRoute(navController = navController)
        }
        composable<ScreenSearch> {
            LaunchedEffect(Unit) {
                crashReporter.setCustomKey("current_screen", "search")
                crashReporter.log("Opened SearchScreen")
            }
            SearchRoute(navController = navController)
        }
        composable<ScreenDetail> {
            val args = it.toRoute<ScreenDetail>()
            LaunchedEffect(args.id) {
                crashReporter.setCustomKey("current_screen", "detail")
                crashReporter.setCustomKey("student_id", args.id.toString())
                crashReporter.log("Opened DetailScreen (id=${args.id})")
            }
            DetailRoute(
                id = args.id,
                source = args.source
            )
        }
    }
}

@Serializable
object ScreenHome

@Serializable
object ScreenSearch


@Serializable
data class ScreenDetail(
    val id: Int,
    val source: String = AnalyticsConstants.SOURCE_UNKNOWN
)
