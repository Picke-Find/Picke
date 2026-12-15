package com.picke.presentation.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.picke.presentation.AppViewModel
import com.picke.presentation.deeplink.DeepLinkInbox
import com.picke.presentation.model.AppUiAction
import com.picke.presentation.model.AppUiEvent
import com.picke.presentation.notification.rememberNotificationPermissionLauncher
import com.picke.presentation.ui.alarm.alarmGraph
import com.picke.presentation.ui.battleentry.battleGraph
import com.picke.presentation.ui.classroom.classGraph
import com.picke.presentation.ui.component.PickeNotificationPermissionBottomSheet
import com.picke.presentation.ui.explore.exploreGraph
import com.picke.presentation.ui.home.homeGraph
import com.picke.presentation.ui.login.LoginScreen
import com.picke.presentation.ui.my.myGraph
import com.picke.presentation.ui.sharedphilosophertype.sharedPhilosopherTypeGraph
import com.picke.presentation.ui.todaybattle.todayBattleGraph
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import org.koin.compose.viewmodel.koinViewModel

private const val LOGIN_EXIT_FADE_MILLIS = 100

@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
    viewModel: AppViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val homeTabReselectEvents = remember { MutableSharedFlow<Unit>(extraBufferCapacity = 1) }
    val notificationPermissionLauncher = rememberNotificationPermissionLauncher(onResult = {})

    val onNavigateToBattle: (Long) -> Unit = { battleId ->
        navController.navigate(AppRoute.BattleRouting(battleId))
    }

    val onNavigateToAlarm: () -> Unit = { navController.navigate(AppRoute.Alarm) }

    val onTabClick: (BottomNavItem) -> Unit = { item ->
        val currentEntry = navController.currentBackStackEntry
        val currentTab = currentEntry?.bottomBarTab()
        when {
            item != currentTab -> navController.navigateToTab(item)

            !currentEntry.destination.hasRoute(item.route::class) -> {
                navController.popBackStack(item.route, inclusive = false)
            }

            item == BottomNavItem.Home -> homeTabReselectEvents.tryEmit(Unit)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                AppUiEvent.RequestNotificationPermission -> notificationPermissionLauncher.launch()
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = AppRoute.Login,
        modifier = modifier.fillMaxSize()
    ) {
        composable<AppRoute.Login>(
            exitTransition = { fadeOut(animationSpec = tween(LOGIN_EXIT_FADE_MILLIS)) }
        ) {
            LoginScreen(
                onNavigateToMain = { isNewUser ->
                    viewModel.onAction(AppUiAction.MainEnter(isNewUser))
                    navController.navigate(AppRoute.Home) {
                        popUpTo(AppRoute.Login) { inclusive = true }
                    }
                }
            )
        }

        homeGraph(
            onNavigateToBattle = onNavigateToBattle,
            onNavigateToAlarm = onNavigateToAlarm,
            onTabClick = onTabClick,
            tabReselectEvents = homeTabReselectEvents,
            isAttendanceSheetDeferred = uiState.isNotificationPermissionSheetVisible
        )

        exploreGraph(
            onNavigateToBattle = onNavigateToBattle,
            onNavigateToAlarm = onNavigateToAlarm,
            onTabClick = onTabClick
        )

        todayBattleGraph(
            onNavigateBack = { navController.popBackStack() },
            onNavigateToScenario = { battleId ->
                navController.navigate(AppRoute.Scenario(battleId)) {
                    popUpTo(AppRoute.TodayBattle) { inclusive = true }
                }
            },
            onNavigateToBattle = { battleId ->
                navController.navigate(AppRoute.BattleRouting(battleId)) {
                    popUpTo(AppRoute.TodayBattle) { inclusive = true }
                }
            }
        )

        classGraph(
            onNavigateBack = { navController.popBackStack() },
            onNavigateToTicket = { navController.navigate(AppRoute.Ticket) },
            onNavigateToTicketRegister = { navController.navigate(AppRoute.TicketRegister) },
            onNavigateToClassJoin = { navController.navigate(AppRoute.ClassJoin) },
            onNavigateToClassDetailAfterJoin = { classId ->
                navController.navigate(AppRoute.ClassDetail(classId)) {
                    popUpTo(AppRoute.ClassJoin) { inclusive = true }
                }
            },
            onNavigateToMyClass = { navController.navigate(AppRoute.MyClass) },
            onNavigateToClassCreate = { navController.navigate(AppRoute.ClassCreate) },
            onNavigateToClassBattlePreview = { battleId ->
                navController.navigate(AppRoute.ClassBattlePreview(battleId))
            },
            onNavigateToClassShareAfterCreate = { classId ->
                navController.navigate(AppRoute.ClassShare(classId)) {
                    popUpTo(AppRoute.ClassCreate) { inclusive = true }
                }
            },
            onNavigateToClassDetail = { classId ->
                navController.navigate(AppRoute.ClassDetail(classId))
            },
            onNavigateToClassEdit = { classId ->
                navController.navigate(AppRoute.ClassEdit(classId))
            },
            onNavigateToClassMember = { classId ->
                navController.navigate(AppRoute.ClassMember(classId))
            },
            onNavigateToClassPreVote = { classId ->
                navController.navigate(AppRoute.ClassPreVote(classId))
            },
            onNavigateToScenario = { battleId, classId ->
                navController.navigate(AppRoute.Scenario(battleId = battleId, classId = classId))
            },
            onNavigateToClassDebate = { classId ->
                navController.navigate(AppRoute.ClassDebate(classId))
            },
            onNavigateToClassPostVote = { classId ->
                navController.navigate(AppRoute.ClassPostVote(classId))
            },
            onNavigateToClassVoteResult = { classId ->
                navController.navigate(AppRoute.ClassVoteResult(classId))
            },
            onNavigateToClassResult = { classId ->
                navController.navigate(AppRoute.ClassResult(classId))
            },
            onNavigateToClassMyOpinion = { classId ->
                navController.navigate(AppRoute.ClassMyOpinion(classId))
            },
            onNavigateToClassShare = { classId ->
                navController.navigate(AppRoute.ClassShare(classId))
            },
            onNavigateToMyClassAfterShare = {
                val isMyClassShown = navController.popBackStack(AppRoute.MyClass, inclusive = false)
                if (!isMyClassShown) {
                    navController.navigate(AppRoute.MyClass) {
                        popUpTo(AppRoute.Class)
                    }
                }
            },
            onNavigateToScenarioAfterVote = { battleId, classId ->
                navController.navigate(AppRoute.Scenario(battleId = battleId, classId = classId)) {
                    popUpTo<AppRoute.ClassPreVote> { inclusive = true }
                }
            },
            onNavigateToClassDebateAfterVote = { classId ->
                navController.navigate(AppRoute.ClassDebate(classId)) {
                    popUpTo<AppRoute.ClassPreVote> { inclusive = true }
                }
            },
            onNavigateToClassPostVoteAfterDebate = { classId ->
                navController.navigate(AppRoute.ClassPostVote(classId)) {
                    popUpTo<AppRoute.ClassDebate> { inclusive = true }
                }
            },
            onNavigateToClassPerspectiveAfterVote = { battleId, classId ->
                val perspectiveRoute = AppRoute.Perspective(battleId = battleId, classId = classId)
                navController.navigate(perspectiveRoute) {
                    popUpTo<AppRoute.ClassPostVote> { inclusive = true }
                }
            },
            onNavigateToClassPerspective = { battleId, classId ->
                navController.navigate(AppRoute.Perspective(battleId = battleId, classId = classId))
            },
            onTabClick = onTabClick
        )

        myGraph(
            navController = navController,
            onTabClick = onTabClick
        )

        alarmGraph(navController = navController)

        battleGraph(navController = navController)

        sharedPhilosopherTypeGraph(navController = navController)
    }

    LaunchedEffect(navController) {
        navController.bindBrowserNavigation()
    }

    LaunchedEffect(navController) {
        DeepLinkInbox.route.filterNotNull().collectLatest { route ->
            navController.currentBackStackEntryFlow.first { entry ->
                !entry.destination.hasRoute(AppRoute.Login::class)
            }
            DeepLinkInbox.consume(route)
            navController.openDeepLink(route)
        }
    }

    if (uiState.isNotificationPermissionSheetVisible) {
        PickeNotificationPermissionBottomSheet(
            onAgree = { viewModel.onAction(AppUiAction.NotificationPermissionAgreeClick) },
            onDismiss = { viewModel.onAction(AppUiAction.NotificationPermissionSheetDismiss) }
        )
    }
}

internal fun NavController.openDeepLink(route: AppRoute) {
    navigateToTabScreen()
    navigate(route)
}