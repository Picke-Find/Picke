package com.picke.presentation.navigation

import androidx.navigation.ExperimentalBrowserHistoryApi
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.bindToBrowserNavigation
import kotlinx.coroutines.flow.first

private val routeArgumentPattern = Regex("""\{.*?\}""")

private fun clearHistoryState(): Unit =
    js("window.history.replaceState(null, '', window.location.href)")

private fun encodeUriComponent(value: String): String = js("encodeURIComponent(value)")

@OptIn(ExperimentalBrowserHistoryApi::class)
internal actual suspend fun NavController.bindBrowserNavigation() {
    currentBackStackEntryFlow.first { entry -> !entry.destination.hasRoute(AppRoute.Login::class) }
    clearHistoryState()
    bindToBrowserNavigation { entry -> entry.urlFragment() }
}

private fun NavBackStackEntry.urlFragment(): String {
    val route = destination.route ?: return ""
    val arguments = arguments ?: return "#$route"
    val filledRoute = route.replace(routeArgumentPattern) { match ->
        val name = match.value.trim('{', '}')
        val type = destination.arguments.getValue(name).type
        val value = type.serializeAsValue(type[arguments, name])
        encodeUriComponent(value)
    }
    return "#$filledRoute"
}