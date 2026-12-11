package com.picke.presentation.navigation

import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import kotlin.reflect.KClass

private val bottomBarTabByRoute: Map<KClass<out AppRoute>, BottomNavItem> = mapOf(
    AppRoute.Home::class to BottomNavItem.Home,
    AppRoute.Explore::class to BottomNavItem.Explore,
    AppRoute.MyClass::class to BottomNavItem.Class,
    AppRoute.ClassDetail::class to BottomNavItem.Class,
    AppRoute.ClassMember::class to BottomNavItem.Class,
    AppRoute.ClassResult::class to BottomNavItem.Class,
    AppRoute.ClassMyOpinion::class to BottomNavItem.Class,
    AppRoute.My::class to BottomNavItem.My,
    AppRoute.Setting::class to BottomNavItem.My,
    AppRoute.SettingAlarm::class to BottomNavItem.My,
    AppRoute.Point::class to BottomNavItem.My,
    AppRoute.BattleProposal::class to BottomNavItem.My,
    AppRoute.PhilosopherType::class to BottomNavItem.My,
    AppRoute.DiscussionHistory::class to BottomNavItem.My,
    AppRoute.ContentHistory::class to BottomNavItem.My,
    AppRoute.Ticket::class to BottomNavItem.My,
    AppRoute.TicketRegister::class to BottomNavItem.My,
    AppRoute.TicketRegisterComplete::class to BottomNavItem.My,
    AppRoute.NoticeEvent::class to BottomNavItem.My,
    AppRoute.NoticeEventDetail::class to BottomNavItem.My
)

fun NavController.navigateToTab(item: BottomNavItem) {
    popUpToTabScreen()
    navigate(item.route) {
        popUpTo(AppRoute.Home) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

fun NavController.popUpToTabScreen(): Boolean {
    if (runCatching { getBackStackEntry(AppRoute.Home) }.isFailure) return false

    while (currentBackStackEntry?.bottomBarTab() == null) {
        if (!popBackStack()) return false
    }

    return true
}

fun NavController.navigateToTabScreen() {
    if (!popUpToTabScreen()) {
        navigate(AppRoute.Home) { popUpTo(0) }
    }
}

internal fun NavBackStackEntry.bottomBarTab(): BottomNavItem? =
    bottomBarTabByRoute.entries
        .firstOrNull { (route, _) -> destination.hasRoute(route) }
        ?.value