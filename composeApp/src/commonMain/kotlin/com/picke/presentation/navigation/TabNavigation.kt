package com.picke.presentation.navigation

import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController

private val bottomBarTabByRoute = mapOf(
    BottomNavItem.Home.route to BottomNavItem.Home,
    BottomNavItem.Explore.route to BottomNavItem.Explore,
    BottomNavItem.My.route to BottomNavItem.My,
    AppRoute.Setting.route to BottomNavItem.My,
    AppRoute.SettingAlarm.route to BottomNavItem.My,
    AppRoute.Point.route to BottomNavItem.My,
    AppRoute.BattleProposal.route to BottomNavItem.My,
    AppRoute.PhilosopherType.route to BottomNavItem.My,
    AppRoute.DiscussionHistory.route to BottomNavItem.My,
    AppRoute.ContentHistory.route to BottomNavItem.My,
    AppRoute.Ticket.route to BottomNavItem.My,
    AppRoute.TicketRegister.route to BottomNavItem.My,
    AppRoute.TicketRegisterComplete.route to BottomNavItem.My,
    AppRoute.NoticeEvent.route to BottomNavItem.My,
    AppRoute.NoticeEventDetail.route to BottomNavItem.My
)

fun NavController.navigateToTab(item: BottomNavItem) {
    popUpToTabScreen()
    navigate(item.route) {
        popUpTo(BottomNavItem.Home.route) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

fun NavController.popUpToTabScreen(): Boolean {
    if (runCatching { getBackStackEntry(BottomNavItem.Home.route) }.isFailure) return false

    while (currentBackStackEntry?.bottomBarTab() == null) {
        if (!popBackStack()) return false
    }

    return true
}

fun NavController.navigateToTabScreen() {
    if (!popUpToTabScreen()) {
        navigate(BottomNavItem.Home.route) { popUpTo(0) }
    }
}

internal fun NavBackStackEntry.bottomBarTab(): BottomNavItem? =
    bottomBarTabByRoute[destination.route]