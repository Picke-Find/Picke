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
import com.picke.presentation.ui.battleentry.battleGraph
import com.picke.presentation.ui.home.homeGraph
import com.picke.presentation.ui.login.LoginScreen
import com.picke.presentation.ui.scenario.ScenarioScreen
import kotlinx.coroutines.flow.MutableSharedFlow

private const val LOGIN_EXIT_FADE_MILLIS = 100

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val homeTabReselectEvents = remember { MutableSharedFlow<Unit>(extraBufferCapacity = 1) }

    val onTabClick: (BottomNavItem) -> Unit = { item ->
        if (item == BottomNavItem.Home) homeTabReselectEvents.tryEmit(Unit)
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
            onNavigateToBattle = { battleId ->
                navController.navigate(AppRoute.BattleRouting.createRoute(battleId))
            },
            onTabClick = onTabClick,
            tabReselectEvents = homeTabReselectEvents
        )

        battleGraph(navController = navController)

        composable(AppRoute.Scenario.route) {
            ScenarioScreen()
        }
    }
}