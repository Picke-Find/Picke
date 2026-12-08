package com.picke.presentation.ui.my

import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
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
    composable<AppRoute.My> { backStackEntry ->
        TabScreen(
            backStackEntry = backStackEntry,
            onTabClick = onTabClick
        ) { contentModifier ->
            MyScreen(
                onNavigateToAlarm = { navController.navigate(AppRoute.Alarm) },
                onNavigateToSetting = { navController.navigate(AppRoute.Setting) },
                onNavigateToPoint = { navController.navigate(AppRoute.Point) },
                onNavigateToPhilosopherType = { navController.navigate(AppRoute.PhilosopherType) },
                onNavigateToDiscussionHistory = { navController.navigate(AppRoute.DiscussionHistory) },
                onNavigateToContentHistory = { navController.navigate(AppRoute.ContentHistory) },
                onNavigateToNoticeEvent = { navController.navigate(AppRoute.NoticeEvent()) },
                onNavigateToTicket = { navController.navigate(AppRoute.Ticket) },
                modifier = contentModifier
            )
        }
    }

    composable<AppRoute.Setting> { backStackEntry ->
        TabScreen(
            backStackEntry = backStackEntry,
            onTabClick = onTabClick
        ) { contentModifier ->
            SettingScreen(
                onNavigateBack = dropUnlessResumed { navController.popBackStack() },
                onNavigateToSettingAlarm = { navController.navigate(AppRoute.SettingAlarm) },
                onNavigateToWithdraw = { navController.navigate(AppRoute.Withdraw) },
                onNavigateToLogin = {
                    navController.navigate(AppRoute.Login) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                modifier = contentModifier
            )
        }
    }

    composable<AppRoute.SettingAlarm> { backStackEntry ->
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

    composable<AppRoute.Point> { backStackEntry ->
        TabScreen(
            backStackEntry = backStackEntry,
            onTabClick = onTabClick
        ) { contentModifier ->
            PointScreen(
                onNavigateBack = dropUnlessResumed { navController.popBackStack() },
                onNavigateToBattleProposal = { navController.navigate(AppRoute.BattleProposal) },
                modifier = contentModifier
            )
        }
    }

    composable<AppRoute.BattleProposal> { backStackEntry ->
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

    composable<AppRoute.PhilosopherType> { backStackEntry ->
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

    composable<AppRoute.DiscussionHistory> { backStackEntry ->
        TabScreen(
            backStackEntry = backStackEntry,
            onTabClick = onTabClick
        ) { contentModifier ->
            DiscussionHistoryScreen(
                onNavigateBack = dropUnlessResumed { navController.popBackStack() },
                onNavigateToPerspective = { battleId ->
                    navController.navigate(AppRoute.Perspective(battleId))
                },
                modifier = contentModifier
            )
        }
    }

    composable<AppRoute.ContentHistory> { backStackEntry ->
        TabScreen(
            backStackEntry = backStackEntry,
            onTabClick = onTabClick
        ) { contentModifier ->
            ContentHistoryScreen(
                onNavigateBack = dropUnlessResumed { navController.popBackStack() },
                onNavigateToComment = { perspectiveId ->
                    navController.navigate(AppRoute.Comment(perspectiveId))
                },
                modifier = contentModifier
            )
        }
    }

    composable<AppRoute.Ticket> { backStackEntry ->
        TabScreen(
            backStackEntry = backStackEntry,
            onTabClick = onTabClick
        ) { contentModifier ->
            TicketScreen(
                onNavigateBack = dropUnlessResumed { navController.popBackStack() },
                onNavigateToRegister = { navController.navigate(AppRoute.TicketRegister) },
                onReplaceWithRegister = {
                    navController.navigate(AppRoute.TicketRegister) {
                        popUpTo(AppRoute.Ticket) { inclusive = true }
                    }
                },
                onNavigateBackAfterLoadFailed = {
                    navController.popBackStack(AppRoute.Ticket, inclusive = true)
                },
                modifier = contentModifier
            )
        }
    }

    composable<AppRoute.TicketRegister> { backStackEntry ->
        TabScreen(
            backStackEntry = backStackEntry,
            onTabClick = onTabClick
        ) { contentModifier ->
            TicketRegisterScreen(
                onNavigateBack = dropUnlessResumed { navController.popBackStack() },
                onNavigateToTicket = {
                    navController.navigate(AppRoute.Ticket) {
                        popUpTo(AppRoute.My)
                    }
                },
                onNavigateToRegisterComplete = {
                    navController.navigate(AppRoute.TicketRegisterComplete) {
                        popUpTo(AppRoute.TicketRegister) { inclusive = true }
                    }
                },
                modifier = contentModifier
            )
        }
    }

    composable<AppRoute.TicketRegisterComplete> { backStackEntry ->
        TabScreen(
            backStackEntry = backStackEntry,
            onTabClick = onTabClick
        ) { contentModifier ->
            TicketRegisterCompleteScreen(
                onNavigateBack = dropUnlessResumed { navController.popBackStack() },
                onNavigateToTicket = {
                    navController.navigate(AppRoute.Ticket) {
                        popUpTo(AppRoute.My)
                    }
                },
                modifier = contentModifier
            )
        }
    }

    composable<AppRoute.NoticeEvent> { backStackEntry ->
        TabScreen(
            backStackEntry = backStackEntry,
            onTabClick = onTabClick
        ) { contentModifier ->
            NoticeEventScreen(
                onNavigateBack = dropUnlessResumed { navController.popBackStack() },
                onNavigateToNoticeEventDetail = { tab, notificationId ->
                    val route = AppRoute.NoticeEventDetail(tab.apiValue, notificationId)
                    navController.navigate(route)
                },
                modifier = contentModifier
            )
        }
    }

    composable<AppRoute.NoticeEventDetail> { backStackEntry ->
        TabScreen(
            backStackEntry = backStackEntry,
            onTabClick = onTabClick
        ) { contentModifier ->
            NoticeEventDetailScreen(
                onNavigateBack = dropUnlessResumed { navController.popBackStack() },
                onNavigateToNoticeEvent = { tab ->
                    navController.navigate(AppRoute.NoticeEvent(tab.apiValue)) {
                        popUpTo<AppRoute.NoticeEvent> { inclusive = true }
                    }
                },
                modifier = contentModifier
            )
        }
    }

    composable<AppRoute.Withdraw> {
        WithdrawScreen(
            onNavigateBack = dropUnlessResumed { navController.popBackStack() },
            onNavigateToLogin = {
                navController.navigate(AppRoute.Login) {
                    popUpTo(0) { inclusive = true }
                }
            }
        )
    }
}