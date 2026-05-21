package com.weathersnap.app.ui.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.google.gson.Gson
import com.weathersnap.app.domain.model.Weather
import com.weathersnap.app.ui.screens.camera.CameraScreen
import com.weathersnap.app.ui.screens.create.CreateReportScreen
import com.weathersnap.app.ui.screens.reports.ReportsScreen
import com.weathersnap.app.ui.screens.weather.WeatherScreen

sealed class Screen(val route: String) {
    object Weather : Screen("weather")
    object CreateReport : Screen("create_report/{weatherJson}") {
        fun createRoute(weather: com.weathersnap.app.domain.model.Weather): String {
            val json = Uri.encode(Gson().toJson(weather))
            return "create_report/$json"
        }
    }
    object Camera : Screen("camera")
    object Reports : Screen("reports")
}

@Composable
fun WeatherNavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Weather.route
    ) {
        composable(Screen.Weather.route) {
            WeatherScreen(
                onCreateReport = { weather ->
                    navController.navigate(Screen.CreateReport.createRoute(weather))
                },
                onViewReports = {
                    navController.navigate(Screen.Reports.route)
                }
            )
        }

        composable(
            route = Screen.CreateReport.route,
            arguments = listOf(
                navArgument("weatherJson") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val capturedUri = backStackEntry.savedStateHandle
                .getStateFlow<String?>("captured_image_uri", null)

            CreateReportScreen(
                capturedImageUriFlow = capturedUri,
                onCapturePhoto = {
                    navController.navigate(Screen.Camera.route)
                },
                onSaveSuccess = {
                    navController.navigate(Screen.Reports.route) {
                        popUpTo(Screen.Weather.route)
                    }
                },
                onCancel = { navController.popBackStack() }
            )
        }

        composable(Screen.Camera.route) {
            CameraScreen(
                onImageCaptured = { uri ->
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set("captured_image_uri", uri.toString())
                    navController.popBackStack()
                },
                onClose = { navController.popBackStack() }
            )
        }

        composable(Screen.Reports.route) {
            ReportsScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
