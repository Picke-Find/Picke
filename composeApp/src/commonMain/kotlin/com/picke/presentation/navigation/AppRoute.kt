package com.picke.presentation.navigation

sealed class AppRoute(val route: String) {
    object Login : AppRoute("login_screen")
    object Home : AppRoute("tab_home")
    object Scenario : AppRoute("scenario_screen")
}