package com.picke.presentation.ui.explore

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.picke.presentation.navigation.AppRoute
import com.picke.presentation.navigation.BottomNavItem
import com.picke.presentation.navigation.TabScreen

fun NavGraphBuilder.exploreGraph(
    onNavigateToBattle: (Long) -> Unit,
    onNavigateToAlarm: () -> Unit,
    onTabClick: (BottomNavItem) -> Unit
) {
    composable<AppRoute.Explore> { backStackEntry ->
        TabScreen(
            backStackEntry = backStackEntry,
            onTabClick = onTabClick
        ) { contentModifier ->
            ExploreScreen(
                onNavigateToBattle = onNavigateToBattle,
                onNavigateToAlarm = onNavigateToAlarm,
                modifier = contentModifier
            )
        }
    }
}