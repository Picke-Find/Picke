package com.picke.presentation.ui.home

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.picke.presentation.navigation.AppRoute
import com.picke.presentation.navigation.BottomNavItem
import com.picke.presentation.navigation.TabScreen
import kotlinx.coroutines.flow.Flow

fun NavGraphBuilder.homeGraph(
    onNavigateToBattle: (Long) -> Unit,
    onNavigateToAlarm: () -> Unit,
    onTabClick: (BottomNavItem) -> Unit,
    tabReselectEvents: Flow<Unit>,
    isAttendanceSheetDeferred: Boolean
) {
    composable<AppRoute.Home> { backStackEntry ->
        TabScreen(
            backStackEntry = backStackEntry,
            onTabClick = onTabClick
        ) { contentModifier ->
            HomeScreen(
                onNavigateToBattle = onNavigateToBattle,
                onNavigateToAlarm = onNavigateToAlarm,
                modifier = contentModifier,
                tabReselectEvents = tabReselectEvents,
                isAttendanceSheetDeferred = isAttendanceSheetDeferred
            )
        }
    }
}