package com.picke.presentation.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.picke.presentation.ui.alarm.alarmGraph
import com.picke.presentation.ui.battleentry.battleGraph
import com.picke.presentation.ui.explore.exploreGraph
import com.picke.presentation.ui.home.homeGraph
import com.picke.presentation.ui.login.LoginScreen
import com.picke.presentation.ui.my.myGraph
import com.picke.presentation.ui.sharedphilosophertype.sharedPhilosopherTypeGraph
import com.picke.presentation.ui.todaybattle.todayBattleGraph
import kotlinx.coroutines.flow.MutableSharedFlow

private const val LOGIN_EXIT_FADE_MILLIS = 100

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val homeTabReselectEvents = remember { MutableSharedFlow<Unit>(extraBufferCapacity = 1) }

    val onNavigateToBattle: (Long) -> Unit = { battleId ->
        navController.navigate(AppRoute.BattleRouting.createRoute(battleId))
    }

    val onNavigateToAlarm: () -> Unit = { navController.navigate(AppRoute.Alarm.route) }

    val onTabClick: (BottomNavItem) -> Unit = { item ->
        val currentEntry = navController.currentBackStackEntry
        val currentTab = currentEntry?.bottomBarTab()
        when {
            item != currentTab -> navController.navigateToTab(item)

            currentEntry.destination.route != item.route -> {
                navController.popBackStack(item.route, inclusive = false)
            }

            item == BottomNavItem.Home -> homeTabReselectEvents.tryEmit(Unit)
        }
    }

    NavHost(
        navController = navController,
        startDestination = AppRoute.Login.route,
        modifier = modifier.fillMaxSize()
    ) {
        composable(
            route = AppRoute.Login.route,
            exitTransition = { fadeOut(animationSpec = tween(LOGIN_EXIT_FADE_MILLIS)) }
        ) {
            LoginScreen(
                onNavigateToMain = {
                    navController.navigate(BottomNavItem.Home.route) {
                        popUpTo(AppRoute.Login.route) { inclusive = true }
                    }
                }
            )
        }

        homeGraph(
            onNavigateToBattle = onNavigateToBattle,
            onNavigateToAlarm = onNavigateToAlarm,
            onTabClick = onTabClick,
            tabReselectEvents = homeTabReselectEvents
        )

        exploreGraph(
            onNavigateToBattle = onNavigateToBattle,
            onNavigateToAlarm = onNavigateToAlarm,
            onTabClick = onTabClick
        )

        todayBattleGraph(
            onNavigateBack = { navController.popBackStack() },
            onNavigateToScenario = { battleId ->
                navController.navigate(AppRoute.Scenario.createRoute(battleId)) {
                    popUpTo(BottomNavItem.TodayBattle.route) { inclusive = true }
                }
            },
            onNavigateToBattle = { battleId ->
                navController.navigate(AppRoute.BattleRouting.createRoute(battleId)) {
                    popUpTo(BottomNavItem.TodayBattle.route) { inclusive = true }
                }
            }
        )

        myGraph(
            navController = navController,
            onTabClick = onTabClick
        )

        alarmGraph(navController = navController)

        battleGraph(navController = navController)

        sharedPhilosopherTypeGraph(navController = navController)
    }
}