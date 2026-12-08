package com.picke.presentation.ui.sharedphilosophertype

import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.picke.presentation.navigation.AppRoute

fun NavGraphBuilder.sharedPhilosopherTypeGraph(navController: NavController) {
    composable<AppRoute.SharedPhilosopherType> {
        SharedPhilosopherTypeScreen(
            onNavigateBack = dropUnlessResumed { navController.popBackStack() },
            onNavigateToHome = {
                navController.navigate(AppRoute.Home) {
                    popUpTo(0) { inclusive = true }
                }
            }
        )
    }
}