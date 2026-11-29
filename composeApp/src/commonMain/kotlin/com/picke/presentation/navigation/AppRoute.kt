package com.picke.presentation.navigation

sealed class AppRoute(val route: String) {
    object Login : AppRoute("login_screen")
    object Scenario : AppRoute("scenario_screen")
}