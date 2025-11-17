package com.example.leafapp.ui.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Camera : Screen("camera")
    object Results : Screen("results")
}

object NavigationRoutes {
    const val HOME = "home"
    const val CAMERA = "camera"
    const val RESULTS = "results"
} 