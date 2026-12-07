package com.picke.presentation.ui.battleentry

import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.picke.presentation.navigation.AppRoute
import com.picke.presentation.navigation.BottomNavItem
import com.picke.presentation.ui.comment.CommentScreen
import com.picke.presentation.ui.perspective.PerspectiveScreen
import com.picke.presentation.ui.scenario.ScenarioScreen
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
            onNavigateToPerspective = { battleId ->
                navController.navigate(AppRoute.Perspective.createRoute(battleId)) {
                    popUpTo(AppRoute.BattleRouting.route) { inclusive = true }
                }
            }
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
            onNavigateToNextStep = { battleId ->
                navController.navigate(AppRoute.Scenario.createRoute(battleId)) {
                    popUpTo(AppRoute.PreVote.route) { inclusive = true }
                }
            }
        )
    }

    composable(
        route = AppRoute.Scenario.route,
        arguments = listOf(navArgument(AppRoute.ARG_BATTLE_ID) { type = NavType.LongType })
    ) {
        ScenarioScreen(
            onNavigateBack = dropUnlessResumed {
                if (navController.previousBackStackEntry == null) {
                    navController.navigate(BottomNavItem.Home.route) {
                        popUpTo(0) { inclusive = true }
                    }
                } else {
                    navController.popBackStack()
                }
            },
            onNavigateToNextStep = { battleId ->
                navController.navigate(AppRoute.PostVote.createRoute(battleId)) {
                    popUpTo(AppRoute.Scenario.route) { inclusive = true }
                }
            }
        )
    }

    composable(
        route = AppRoute.PostVote.route,
        arguments = listOf(navArgument(AppRoute.ARG_BATTLE_ID) { type = NavType.LongType })
    ) {
        VoteScreen(
            voteType = VoteType.POST,
            onNavigateBack = dropUnlessResumed { navController.popBackStack() },
            onNavigateToNextStep = { battleId ->
                navController.navigate(AppRoute.Perspective.createRoute(battleId)) {
                    popUpTo(AppRoute.PostVote.route) { inclusive = true }
                }
            }
        )
    }

    composable(
        route = AppRoute.Perspective.route,
        arguments = listOf(navArgument(AppRoute.ARG_BATTLE_ID) { type = NavType.LongType })
    ) {
        PerspectiveScreen(
            onNavigateBack = dropUnlessResumed {
                if (navController.previousBackStackEntry == null) {
                    navController.navigate(BottomNavItem.Home.route) {
                        popUpTo(0) { inclusive = true }
                    }
                } else {
                    navController.popBackStack()
                }
            },
            onNavigateToComment = { perspectiveId ->
                navController.navigate(AppRoute.Comment.createRoute(perspectiveId))
            }
        )
    }

    composable(
        route = AppRoute.Comment.route,
        arguments = listOf(
            navArgument(AppRoute.ARG_PERSPECTIVE_ID) { type = NavType.LongType },
            navArgument(AppRoute.ARG_COMMENT_ID) {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            }
        )
    ) {
        CommentScreen(onNavigateBack = dropUnlessResumed { navController.popBackStack() })
    }
}