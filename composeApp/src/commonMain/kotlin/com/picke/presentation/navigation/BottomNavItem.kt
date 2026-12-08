package com.picke.presentation.navigation

import com.picke.resources.Res
import com.picke.resources.bottom_nav_class
import com.picke.resources.bottom_nav_explore
import com.picke.resources.bottom_nav_home
import com.picke.resources.bottom_nav_my
import com.picke.resources.bottom_nav_today_battle
import com.picke.resources.ic_nav_battle
import com.picke.resources.ic_nav_classroom
import com.picke.resources.ic_nav_explore
import com.picke.resources.ic_nav_home
import com.picke.resources.ic_nav_my
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource

sealed class BottomNavItem(
    val route: AppRoute,
    val title: StringResource,
    val icon: DrawableResource,
    val isAvailable: Boolean
) {
    object Home : BottomNavItem(
        route = AppRoute.Home,
        title = Res.string.bottom_nav_home,
        icon = Res.drawable.ic_nav_home,
        isAvailable = true
    )

    object Explore : BottomNavItem(
        route = AppRoute.Explore,
        title = Res.string.bottom_nav_explore,
        icon = Res.drawable.ic_nav_explore,
        isAvailable = true
    )

    object TodayBattle : BottomNavItem(
        route = AppRoute.TodayBattle,
        title = Res.string.bottom_nav_today_battle,
        icon = Res.drawable.ic_nav_battle,
        isAvailable = true
    )

    object Class : BottomNavItem(
        route = AppRoute.Class,
        title = Res.string.bottom_nav_class,
        icon = Res.drawable.ic_nav_classroom,
        isAvailable = false
    )

    object My : BottomNavItem(
        route = AppRoute.My,
        title = Res.string.bottom_nav_my,
        icon = Res.drawable.ic_nav_my,
        isAvailable = true
    )

    companion object {
        val entries: List<BottomNavItem> by lazy { listOf(Home, Explore, TodayBattle, Class, My) }
    }
}