package com.picke.presentation.ui.home

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.picke.presentation.navigation.BottomNavItem
import com.picke.presentation.navigation.TabScreen
import kotlinx.coroutines.flow.Flow

fun NavGraphBuilder.homeGraph(
    onNavigateToBattle: (Long) -> Unit,
    onTabClick: (BottomNavItem) -> Unit,
    tabReselectEvents: Flow<Unit>
) {
    composable(BottomNavItem.Home.route) { backStackEntry ->
        TabScreen(
            backStackEntry = backStackEntry,
            onTabClick = onTabClick
        ) { contentModifier ->
            HomeScreen(
                onNavigateToBattle = onNavigateToBattle,
                modifier = contentModifier,
                tabReselectEvents = tabReselectEvents
            )
        }
    }
}