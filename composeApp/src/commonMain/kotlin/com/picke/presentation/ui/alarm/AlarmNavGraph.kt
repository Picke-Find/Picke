package com.picke.presentation.ui.alarm

import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.picke.presentation.navigation.AppRoute
import com.picke.presentation.navigation.BottomNavItem
import com.picke.presentation.navigation.navigateToTab

fun NavGraphBuilder.alarmGraph(navController: NavController) {
    composable<AppRoute.Alarm> {
        AlarmScreen(
            onNavigateBack = dropUnlessResumed { navController.popBackStack() },
            onNavigateToBattle = { battleId ->
                navController.navigate(AppRoute.BattleRouting(battleId))
            },
            onNavigateToComment = { perspectiveId, commentId ->
                val route = AppRoute.Comment(perspectiveId = perspectiveId, commentId = commentId)
                navController.navigate(route)
            },
            onNavigateToTodayBattle = { navController.navigateToTab(BottomNavItem.TodayBattle) },
            onNavigateToPoint = { navController.navigate(AppRoute.Point) },
            onNavigateToNoticeEventDetail = { category, notificationId ->
                val route =
                    AppRoute.NoticeEventDetail(category.apiValue, notificationId)
                navController.navigate(route)
            }
        )
    }
}