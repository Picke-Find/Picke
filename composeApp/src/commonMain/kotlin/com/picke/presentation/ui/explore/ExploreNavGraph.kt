package com.picke.presentation.ui.explore

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.picke.presentation.navigation.BottomNavItem
import com.picke.presentation.navigation.TabScreen

fun NavGraphBuilder.exploreGraph(
    onNavigateToBattle: (Long) -> Unit,
    onNavigateToAlarm: () -> Unit,
    onTabClick: (BottomNavItem) -> Unit
) {
    composable(BottomNavItem.Explore.route) { backStackEntry ->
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