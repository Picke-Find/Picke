package com.picke.presentation.ui.sharedphilosophertype

import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.picke.presentation.navigation.AppRoute
import com.picke.presentation.navigation.BottomNavItem

fun NavGraphBuilder.sharedPhilosopherTypeGraph(navController: NavController) {
    composable(
        route = AppRoute.SharedPhilosopherType.route,
        arguments = listOf(navArgument(AppRoute.ARG_SHARE_KEY) { type = NavType.StringType })
    ) {
        SharedPhilosopherTypeScreen(
            onNavigateBack = dropUnlessResumed { navController.popBackStack() },
            onNavigateToHome = {
                navController.navigate(BottomNavItem.Home.route) {
                    popUpTo(0) { inclusive = true }
                }
            }
        )
    }
}