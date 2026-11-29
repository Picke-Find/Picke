package com.picke.presentation.ui.battleentry

import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.picke.presentation.navigation.AppRoute
import com.picke.presentation.navigation.BottomNavItem
import com.picke.presentation.navigation.navigateToTabScreen
import com.picke.presentation.ui.vote.VoteScreen
import com.picke.presentation.ui.vote.model.VoteType

fun NavGraphBuilder.battleGraph(navController: NavController) {
    composable(
        route = AppRoute.BattleRouting.route,
        arguments = listOf(navArgument(AppRoute.ARG_BATTLE_ID) { type = NavType.LongType })
    ) {
        BattleRoutingScreen(
            onNavigateBack = dropUnlessResumed { navController.popBackStack() },
            onNavigateToPreVote = { battleId ->
                navController.navigate(AppRoute.PreVote.createRoute(battleId)) {
                    popUpTo(AppRoute.BattleRouting.route) { inclusive = true }
                }
            },
            onNavigateToTabScreen = { navController.navigateToTabScreen() }
        )
    }

    composable(
        route = AppRoute.PreVote.route,
        arguments = listOf(navArgument(AppRoute.ARG_BATTLE_ID) { type = NavType.LongType })
    ) {
        VoteScreen(
            voteType = VoteType.PRE,
            onNavigateBack = dropUnlessResumed {
                if (navController.previousBackStackEntry == null) {
                    navController.navigate(BottomNavItem.Home.route) {
                        popUpTo(0) { inclusive = true }
                    }
                } else {
                    navController.popBackStack()
                }
            },
            onNavigateToPostVote = { battleId ->
                navController.navigate(AppRoute.PostVote.createRoute(battleId)) {
                    popUpTo(AppRoute.PreVote.route) { inclusive = true }
                }
            },
            onNavigateToTabScreen = { navController.navigateToTabScreen() }
        )
    }

    composable(
        route = AppRoute.PostVote.route,
        arguments = listOf(navArgument(AppRoute.ARG_BATTLE_ID) { type = NavType.LongType })
    ) {
        VoteScreen(
            voteType = VoteType.POST,
            onNavigateBack = dropUnlessResumed { navController.popBackStack() },
            onNavigateToPostVote = {},
            onNavigateToTabScreen = { navController.navigateToTabScreen() }
        )
    }
}