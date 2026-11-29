package com.picke.presentation.navigation

import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController

private val bottomBarTabByRoute = mapOf(
    BottomNavItem.Home.route to BottomNavItem.Home
)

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