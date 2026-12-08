package com.picke.presentation.ui.alarm

import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.picke.presentation.navigation.AppRoute
import com.picke.presentation.navigation.BottomNavItem
import com.picke.presentation.navigation.navigateToTab

fun NavGraphBuilder.alarmGraph(navController: NavController) {
    composable(AppRoute.Alarm.route) {
        AlarmScreen(
            onNavigateBack = dropUnlessResumed { navController.popBackStack() },
            onNavigateToBattle = { battleId ->
                navController.navigate(AppRoute.BattleRouting.createRoute(battleId))
            },
            onNavigateToComment = { perspectiveId, commentId ->
                navController.navigate(AppRoute.Comment.createRoute(perspectiveId, commentId))
            },
            onNavigateToTodayBattle = { navController.navigateToTab(BottomNavItem.TodayBattle) },
            onNavigateToPoint = { navController.navigate(AppRoute.Point.route) },
            onNavigateToNoticeEventDetail = { category, notificationId ->
                val route =
                    AppRoute.NoticeEventDetail.createRoute(category.apiValue, notificationId)
                navController.navigate(route)
            }
        )
    }
}