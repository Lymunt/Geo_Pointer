package com.example.custom_gps_pointer.ui.navigation

sealed class Screen(val route: String) {
    object List : Screen("list")
    object Map : Screen("map")
    object Compass : Screen("compass/{pointId}") {
        fun createRoute(pointId: Int) = "compass/$pointId"
    }
}

