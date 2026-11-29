package com.picke.presentation.navigation

import androidx.navigation.NavBackStackEntry

private val bottomBarTabByRoute = mapOf(
    BottomNavItem.Home.route to BottomNavItem.Home
)

internal fun NavBackStackEntry.bottomBarTab(): BottomNavItem? = bottomBarTabByRoute[destination.route]