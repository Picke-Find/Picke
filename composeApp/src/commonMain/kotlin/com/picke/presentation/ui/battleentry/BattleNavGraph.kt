package com.picke.presentation.ui.battleentry

import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.picke.presentation.navigation.AppRoute
import com.picke.presentation.ui.comment.CommentScreen
import com.picke.presentation.ui.perspective.PerspectiveScreen
import com.picke.presentation.ui.scenario.ScenarioScreen
import com.picke.presentation.ui.vote.VoteScreen
import com.picke.presentation.ui.vote.model.VoteType

fun NavGraphBuilder.battleGraph(navController: NavController) {
    composable<AppRoute.BattleRouting> {
        BattleRoutingScreen(
            onNavigateBack = dropUnlessResumed { navController.popBackStack() },
            onNavigateToPreVote = { battleId ->
                navController.navigate(AppRoute.PreVote(battleId)) {
                    popUpTo<AppRoute.BattleRouting> { inclusive = true }
                }
            },
            onNavigateToPerspective = { battleId ->
                navController.navigate(AppRoute.Perspective(battleId)) {
                    popUpTo<AppRoute.BattleRouting> { inclusive = true }
                }
            }
        )
    }

    composable<AppRoute.PreVote> {
        VoteScreen(
            voteType = VoteType.PRE,
            onNavigateBack = dropUnlessResumed {
                if (navController.previousBackStackEntry == null) {
                    navController.navigate(AppRoute.Home) {
                        popUpTo(0) { inclusive = true }
                    }
                } else {
                    navController.popBackStack()
                }
            },
            onNavigateToNextStep = { battleId ->
                navController.navigate(AppRoute.Scenario(battleId)) {
                    popUpTo<AppRoute.PreVote> { inclusive = true }
                }
            }
        )
    }

    composable<AppRoute.Scenario> {
        ScenarioScreen(
            onNavigateBack = dropUnlessResumed {
                if (navController.previousBackStackEntry == null) {
                    navController.navigate(AppRoute.Home) {
                        popUpTo(0) { inclusive = true }
                    }
                } else {
                    navController.popBackStack()
                }
            },
            onNavigateToNextStep = { battleId ->
                navController.navigate(AppRoute.PostVote(battleId)) {
                    popUpTo<AppRoute.Scenario> { inclusive = true }
                }
            },
            onNavigateToClassPostVote = { classId ->
                navController.navigate(AppRoute.ClassPostVote(classId)) {
                    popUpTo<AppRoute.Scenario> { inclusive = true }
                }
            }
        )
    }

    composable<AppRoute.PostVote> {
        VoteScreen(
            voteType = VoteType.POST,
            onNavigateBack = dropUnlessResumed { navController.popBackStack() },
            onNavigateToNextStep = { battleId ->
                navController.navigate(AppRoute.Perspective(battleId)) {
                    popUpTo<AppRoute.PostVote> { inclusive = true }
                }
            }
        )
    }

    composable<AppRoute.Perspective> {
        PerspectiveScreen(
            onNavigateBack = dropUnlessResumed {
                if (navController.previousBackStackEntry == null) {
                    navController.navigate(AppRoute.Home) {
                        popUpTo(0) { inclusive = true }
                    }
                } else {
                    navController.popBackStack()
                }
            },
            onNavigateToClassResult = { classId ->
                navController.navigate(AppRoute.ClassResult(classId))
            },
            onNavigateToComment = { perspectiveId, classId ->
                val route = AppRoute.Comment(perspectiveId = perspectiveId, classId = classId)
                navController.navigate(route)
            }
        )
    }

    composable<AppRoute.Comment> {
        CommentScreen(onNavigateBack = dropUnlessResumed { navController.popBackStack() })
    }
}