// app/src/main/java/com/ambuj/weathersnap/ui/navigation/AppNavigation.kt
package com.ambuj.weathersnap.ui.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ambuj.weathersnap.ui.camera.CameraScreen
import com.ambuj.weathersnap.ui.createreport.CreateReportScreen
import com.ambuj.weathersnap.ui.reports.ReportsScreen
import com.ambuj.weathersnap.ui.weather.WeatherScreen

object Routes {
    const val WEATHER = "weather"
    const val REPORTS = "reports"
    const val CREATE_REPORT = "create_report/{draftId}"
    const val CAMERA = "camera/{draftId}"
    fun createReport(draftId: String) = "create_report/$draftId"
    fun camera(draftId: String) = "camera/$draftId"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.WEATHER,
        enterTransition = { fadeIn() + slideInHorizontally { it / 4 } },
        exitTransition = { fadeOut() + slideOutHorizontally { -it / 4 } },
        popEnterTransition = { fadeIn() + slideInHorizontally { -it / 4 } },
        popExitTransition = { fadeOut() + slideOutHorizontally { it / 4 } }
    ) {
        composable(Routes.WEATHER) {
            WeatherScreen(
                onNavigateToCreateReport = { draftId ->
                    navController.navigate(Routes.createReport(draftId))
                },
                onNavigateToReports = {
                    navController.navigate(Routes.REPORTS)
                }
            )
        }

        composable(
            route = Routes.CREATE_REPORT,
            arguments = listOf(navArgument("draftId") { type = NavType.StringType })
        ) { entry ->
            val savedState = entry.savedStateHandle
            // Use individual typed keys — avoids Long→Int boxing bug when Map<String,Any?> is bundled
            val origPath  = savedState.get<String>("cap_orig_path")
            val compPath  = savedState.get<String>("cap_comp_path")
            val origKb    = savedState.get<Long>("cap_orig_kb")
            val compKb    = savedState.get<Long>("cap_comp_kb")
            val hasCaptureResult = origPath != null && compPath != null
            CreateReportScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToCamera = { draftId -> navController.navigate(Routes.camera(draftId)) },
                onNavigateToReports = {
                    navController.popBackStack(Routes.WEATHER, inclusive = false)
                    navController.navigate(Routes.REPORTS)
                },
                captureOrigPath = origPath,
                captureCompPath = compPath,
                captureOrigKb = origKb ?: 0L,
                captureCompKb = compKb ?: 0L,
                hasCaptureResult = hasCaptureResult,
                onCameraResultConsumed = {
                    savedState.remove<String>("cap_orig_path")
                    savedState.remove<String>("cap_comp_path")
                    savedState.remove<Long>("cap_orig_kb")
                    savedState.remove<Long>("cap_comp_kb")
                }
            )
        }

        composable(
            route = Routes.CAMERA,
            arguments = listOf(navArgument("draftId") { type = NavType.StringType })
        ) {
            CameraScreen(
                onClose = { navController.popBackStack() },
                onCaptured = { result ->
                    // Store each value with its own typed key — no boxing issues
                    navController.previousBackStackEntry?.savedStateHandle?.let { sh ->
                        sh["cap_orig_path"] = result.originalPath
                        sh["cap_comp_path"] = result.compressedPath
                        sh["cap_orig_kb"]   = result.originalKb
                        sh["cap_comp_kb"]   = result.compressedKb
                    }
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.REPORTS) {
            ReportsScreen(onNavigateBack = { navController.popBackStack() })
        }
    }
}
