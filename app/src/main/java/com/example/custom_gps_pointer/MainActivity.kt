package com.example.custom_gps_pointer

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.custom_gps_pointer.ui.navigation.Screen
import com.example.custom_gps_pointer.ui.screens.CompassScreen
import com.example.custom_gps_pointer.ui.screens.ListScreen
import com.example.custom_gps_pointer.ui.screens.MapScreen
import com.example.custom_gps_pointer.ui.theme.Custom_GPS_PointerTheme
import com.example.custom_gps_pointer.ui.viewmodel.GeoPointViewModel

class MainActivity : ComponentActivity() {
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        // Handle permissions results if needed
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        requestPermissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )

        setContent {
            Custom_GPS_PointerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()
                }
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val viewModel: GeoPointViewModel = viewModel()

    NavHost(navController = navController, startDestination = Screen.List.route) {
        composable(Screen.List.route) {
            ListScreen(
                viewModel = viewModel,
                onAddPoint = { navController.navigate(Screen.Map.route) },
                onSelectPoint = { point ->
                    navController.navigate(Screen.Compass.createRoute(point.id))
                }
            )
        }
        composable(Screen.Map.route) {
            MapScreen(
                onPointSaved = { name, address, lat, lng ->
                    viewModel.addGeoPoint(name, address, lat, lng)
                },
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = Screen.Compass.route,
            arguments = listOf(navArgument("pointId") { type = NavType.IntType })
        ) { backStackEntry ->
            val pointId = backStackEntry.arguments?.getInt("pointId") ?: return@composable
            CompassScreen(
                pointId = pointId,
                geoViewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
