package com.picke.presentation.ui.my

import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.picke.presentation.navigation.AppRoute
import com.picke.presentation.navigation.BottomNavItem
import com.picke.presentation.navigation.TabScreen
import com.picke.presentation.ui.my.battleproposal.BattleProposalScreen
import com.picke.presentation.ui.my.contenthistory.ContentHistoryScreen
import com.picke.presentation.ui.my.discussionhistory.DiscussionHistoryScreen
import com.picke.presentation.ui.my.noticeevent.NoticeEventScreen
import com.picke.presentation.ui.my.noticeevent.noticeeventdetail.NoticeEventDetailScreen
import com.picke.presentation.ui.my.philosophertype.PhilosopherTypeScreen
import com.picke.presentation.ui.my.point.PointScreen
import com.picke.presentation.ui.my.setting.SettingScreen
import com.picke.presentation.ui.my.setting.alarm.SettingAlarmScreen
import com.picke.presentation.ui.my.setting.withdraw.WithdrawScreen
import com.picke.presentation.ui.my.ticket.TicketScreen
import com.picke.presentation.ui.my.ticket.ticketregister.TicketRegisterScreen
import com.picke.presentation.ui.my.ticket.ticketregistercomplete.TicketRegisterCompleteScreen

fun NavGraphBuilder.myGraph(
    navController: NavController,
    onTabClick: (BottomNavItem) -> Unit
) {
    composable(BottomNavItem.My.route) { backStackEntry ->
        TabScreen(
            backStackEntry = backStackEntry,
            onTabClick = onTabClick
        ) { contentModifier ->
            MyScreen(
                onNavigateToAlarm = { navController.navigate(AppRoute.Alarm.route) },
                onNavigateToSetting = { navController.navigate(AppRoute.Setting.route) },
                onNavigateToPoint = { navController.navigate(AppRoute.Point.route) },
                onNavigateToPhilosopherType = { navController.navigate(AppRoute.PhilosopherType.route) },
                onNavigateToDiscussionHistory = { navController.navigate(AppRoute.DiscussionHistory.route) },
                onNavigateToContentHistory = { navController.navigate(AppRoute.ContentHistory.route) },
                onNavigateToNoticeEvent = { navController.navigate(AppRoute.NoticeEvent.createRoute()) },
                onNavigateToTicket = { navController.navigate(AppRoute.Ticket.route) },
                modifier = contentModifier
            )
        }
    }

    composable(AppRoute.Setting.route) { backStackEntry ->
        TabScreen(
            backStackEntry = backStackEntry,
            onTabClick = onTabClick
        ) { contentModifier ->
            SettingScreen(
                onNavigateBack = dropUnlessResumed { navController.popBackStack() },
                onNavigateToSettingAlarm = { navController.navigate(AppRoute.SettingAlarm.route) },
                onNavigateToWithdraw = { navController.navigate(AppRoute.Withdraw.route) },
                onNavigateToLogin = {
                    navController.navigate(AppRoute.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                modifier = contentModifier
            )
        }
    }

    composable(AppRoute.SettingAlarm.route) { backStackEntry ->
        TabScreen(
            backStackEntry = backStackEntry,
            onTabClick = onTabClick
        ) { contentModifier ->
            SettingAlarmScreen(
                onNavigateBack = dropUnlessResumed { navController.popBackStack() },
                modifier = contentModifier
            )
        }
    }

    composable(AppRoute.Point.route) { backStackEntry ->
        TabScreen(
            backStackEntry = backStackEntry,
            onTabClick = onTabClick
        ) { contentModifier ->
            PointScreen(
                onNavigateBack = dropUnlessResumed { navController.popBackStack() },
                onNavigateToBattleProposal = { navController.navigate(AppRoute.BattleProposal.route) },
                modifier = contentModifier
            )
        }
    }

    composable(AppRoute.BattleProposal.route) { backStackEntry ->
        TabScreen(
            backStackEntry = backStackEntry,
            onTabClick = onTabClick
        ) { contentModifier ->
            BattleProposalScreen(
                onNavigateBack = dropUnlessResumed { navController.popBackStack() },
                onNavigateToExplore = { onTabClick(BottomNavItem.Explore) },
                modifier = contentModifier
            )
        }
    }

    composable(AppRoute.PhilosopherType.route) { backStackEntry ->
        TabScreen(
            backStackEntry = backStackEntry,
            onTabClick = onTabClick
        ) { contentModifier ->
            PhilosopherTypeScreen(
                onNavigateBack = dropUnlessResumed { navController.popBackStack() },
                modifier = contentModifier
            )
        }
    }

    composable(AppRoute.DiscussionHistory.route) { backStackEntry ->
        TabScreen(
            backStackEntry = backStackEntry,
            onTabClick = onTabClick
        ) { contentModifier ->
            DiscussionHistoryScreen(
                onNavigateBack = dropUnlessResumed { navController.popBackStack() },
                onNavigateToPerspective = { battleId ->
                    navController.navigate(AppRoute.Perspective.createRoute(battleId))
                },
                modifier = contentModifier
            )
        }
    }

    composable(AppRoute.ContentHistory.route) { backStackEntry ->
        TabScreen(
            backStackEntry = backStackEntry,
            onTabClick = onTabClick
        ) { contentModifier ->
            ContentHistoryScreen(
                onNavigateBack = dropUnlessResumed { navController.popBackStack() },
                onNavigateToComment = { perspectiveId ->
                    navController.navigate(AppRoute.Comment.createRoute(perspectiveId))
                },
                modifier = contentModifier
            )
        }
    }

    composable(AppRoute.Ticket.route) { backStackEntry ->
        TabScreen(
            backStackEntry = backStackEntry,
            onTabClick = onTabClick
        ) { contentModifier ->
            TicketScreen(
                onNavigateBack = dropUnlessResumed { navController.popBackStack() },
                onNavigateToRegister = { navController.navigate(AppRoute.TicketRegister.route) },
                onReplaceWithRegister = {
                    navController.navigate(AppRoute.TicketRegister.route) {
                        popUpTo(AppRoute.Ticket.route) { inclusive = true }
                    }
                },
                onNavigateBackAfterLoadFailed = {
                    navController.popBackStack(AppRoute.Ticket.route, inclusive = true)
                },
                modifier = contentModifier
            )
        }
    }

    composable(AppRoute.TicketRegister.route) { backStackEntry ->
        TabScreen(
            backStackEntry = backStackEntry,
            onTabClick = onTabClick
        ) { contentModifier ->
            TicketRegisterScreen(
                onNavigateBack = dropUnlessResumed { navController.popBackStack() },
                onNavigateToTicket = {
                    navController.navigate(AppRoute.Ticket.route) {
                        popUpTo(BottomNavItem.My.route)
                    }
                },
                onNavigateToRegisterComplete = {
                    navController.navigate(AppRoute.TicketRegisterComplete.route) {
                        popUpTo(AppRoute.TicketRegister.route) { inclusive = true }
                    }
                },
                modifier = contentModifier
            )
        }
    }

    composable(AppRoute.TicketRegisterComplete.route) { backStackEntry ->
        TabScreen(
            backStackEntry = backStackEntry,
            onTabClick = onTabClick
        ) { contentModifier ->
            TicketRegisterCompleteScreen(
                onNavigateBack = dropUnlessResumed { navController.popBackStack() },
                onNavigateToTicket = {
                    navController.navigate(AppRoute.Ticket.route) {
                        popUpTo(BottomNavItem.My.route)
                    }
                },
                modifier = contentModifier
            )
        }
    }

    composable(
        route = AppRoute.NoticeEvent.route,
        arguments = listOf(
            navArgument(AppRoute.ARG_NOTICE_EVENT_TAB) {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            }
        )
    ) { backStackEntry ->
        TabScreen(
            backStackEntry = backStackEntry,
            onTabClick = onTabClick
        ) { contentModifier ->
            NoticeEventScreen(
                onNavigateBack = dropUnlessResumed { navController.popBackStack() },
                onNavigateToNoticeEventDetail = { tab, notificationId ->
                    val route = AppRoute.NoticeEventDetail.createRoute(tab.apiValue, notificationId)
                    navController.navigate(route)
                },
                modifier = contentModifier
            )
        }
    }

    composable(
        route = AppRoute.NoticeEventDetail.route,
        arguments = listOf(
            navArgument(AppRoute.ARG_NOTICE_EVENT_TAB) { type = NavType.StringType },
            navArgument(AppRoute.ARG_NOTIFICATION_ID) { type = NavType.LongType }
        )
    ) { backStackEntry ->
        TabScreen(
            backStackEntry = backStackEntry,
            onTabClick = onTabClick
        ) { contentModifier ->
            NoticeEventDetailScreen(
                onNavigateBack = dropUnlessResumed { navController.popBackStack() },
                onNavigateToNoticeEvent = { tab ->
                    navController.navigate(AppRoute.NoticeEvent.createRoute(tab.apiValue)) {
                        popUpTo(AppRoute.NoticeEvent.route) { inclusive = true }
                    }
                },
                modifier = contentModifier
            )
        }
    }

    composable(AppRoute.Withdraw.route) {
        WithdrawScreen(
            onNavigateBack = dropUnlessResumed { navController.popBackStack() },
            onNavigateToLogin = {
                navController.navigate(AppRoute.Login.route) {
                    popUpTo(0) { inclusive = true }
                }
            }
        )
    }
}