package com.picke.presentation.navigation

import androidx.navigation.ExperimentalBrowserHistoryApi
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.bindToBrowserNavigation
import androidx.navigation.toRoute
import com.picke.presentation.deeplink.deepLinkRoute
import com.picke.presentation.deeplink.isShareLinkPath
import com.picke.presentation.util.decodeUriComponent
import com.picke.presentation.util.encodeUriComponent
import com.picke.presentation.util.locationHref
import com.picke.presentation.util.readSessionValue
import com.picke.presentation.util.removeSessionValue
import com.picke.presentation.util.replacePath
import com.picke.presentation.util.saveSessionValue
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private const val PENDING_ROUTE_STORAGE_KEY = "pending_route"
private const val PENDING_DEEP_LINK_STORAGE_KEY = "pending_deep_link"
private const val HOME_PATH = "/"

private val routeArgumentPattern = Regex("""\{.*?\}""")

private fun locationHash(): String = js("window.location.hash")

private fun addAddressInputListener(onAddressInput: () -> Unit): JsAny = js(
    """(() => {
        const listener = (event) => {
            if (event.state === null) onAddressInput();
        };
        window.addEventListener('popstate', listener);
        return listener;
    })()"""
)

private fun removeAddressInputListener(listener: JsAny): Unit =
    js("window.removeEventListener('popstate', listener)")

@OptIn(ExperimentalBrowserHistoryApi::class)
internal actual suspend fun NavController.bindBrowserNavigation() {
    savePendingRoute()
    savePendingDeepLink()
    currentBackStackEntryFlow.first { entry -> !entry.destination.hasRoute(AppRoute.Login::class) }
    takePendingRoute()?.let { route -> restoreRoute(route) }
    takePendingDeepLink()?.let { route -> openDeepLink(route) }
    replacePath(locationHref())
    coroutineScope {
        launch {
            bindToBrowserNavigation { entry -> entry.urlFragment() }
        }
        addressInputs().collect {
            restoreRoute(addressRoute())
        }
    }
}

private fun addressRoute(): String = decodeUriComponent(locationHash().removePrefix("#"))

private fun savePendingRoute() {
    val route = addressRoute()
    if (route.isNotEmpty()) saveSessionValue(PENDING_ROUTE_STORAGE_KEY, route)
}

private fun takePendingRoute(): String? {
    val route = readSessionValue(PENDING_ROUTE_STORAGE_KEY)
    removeSessionValue(PENDING_ROUTE_STORAGE_KEY)
    return route.ifEmpty { null }
}

private fun savePendingDeepLink() {
    val url = locationHref()
    if (!isShareLinkPath(url)) return

    if (deepLinkRoute(url) != null) saveSessionValue(PENDING_DEEP_LINK_STORAGE_KEY, url)
    replacePath(HOME_PATH)
}

private fun takePendingDeepLink(): AppRoute? {
    val url = readSessionValue(PENDING_DEEP_LINK_STORAGE_KEY)
    removeSessionValue(PENDING_DEEP_LINK_STORAGE_KEY)
    return deepLinkRoute(url)
}

private fun addressInputs(): Flow<Unit> = callbackFlow {
    val listener = addAddressInputListener { trySend(Unit) }
    awaitClose { removeAddressInputListener(listener) }
}

private fun NavController.restoreRoute(route: String) {
    try {
        navigate(route)
    } catch (_: IllegalArgumentException) {
        return
    }
    val entry = currentBackStackEntry ?: return
    val destination = entry.destination
    val flowEntryRoute = entry.flowEntryRoute()
    popBackStack()
    when {
        destination.hasRoute(AppRoute.Login::class) -> Unit

        flowEntryRoute != null -> {
            val flowEntryDestination = graph.findNode(flowEntryRoute) ?: return
            navigateToTab(flowEntryDestination.restoreTab())
            navigate(flowEntryRoute)
        }

        else -> {
            val tab = destination.restoreTab()
            navigateToTab(tab)
            if (!destination.hasRoute(tab.route::class)) navigate(route)
        }
    }
}

private fun NavBackStackEntry.flowEntryRoute(): AppRoute? = when {
    destination.hasRoute(AppRoute.PreVote::class) -> {
        AppRoute.BattleRouting(toRoute<AppRoute.PreVote>().battleId)
    }

    destination.hasRoute(AppRoute.Scenario::class) -> {
        val scenario = toRoute<AppRoute.Scenario>()
        val classId = scenario.classId
        if (classId == null) {
            AppRoute.BattleRouting(scenario.battleId)
        } else {
            AppRoute.ClassDetail(classId)
        }
    }

    destination.hasRoute(AppRoute.PostVote::class) -> {
        AppRoute.BattleRouting(toRoute<AppRoute.PostVote>().battleId)
    }

    destination.hasRoute(AppRoute.ClassPreVote::class) -> {
        AppRoute.ClassDetail(toRoute<AppRoute.ClassPreVote>().classId)
    }

    destination.hasRoute(AppRoute.ClassDebate::class) -> {
        AppRoute.ClassDetail(toRoute<AppRoute.ClassDebate>().classId)
    }

    destination.hasRoute(AppRoute.ClassPostVote::class) -> {
        AppRoute.ClassDetail(toRoute<AppRoute.ClassPostVote>().classId)
    }

    destination.hasRoute(AppRoute.ClassVoteResult::class) -> {
        AppRoute.ClassDetail(toRoute<AppRoute.ClassVoteResult>().classId)
    }

    else -> null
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