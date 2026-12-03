package com.picke.presentation.ui.my

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.picke.presentation.navigation.BottomNavItem
import com.picke.presentation.navigation.TabScreen

fun NavGraphBuilder.myGraph(onTabClick: (BottomNavItem) -> Unit) {
    composable(BottomNavItem.My.route) { backStackEntry ->
        TabScreen(
            backStackEntry = backStackEntry,
            onTabClick = onTabClick
        ) { contentModifier ->
            MyScreen(modifier = contentModifier)
        }
    }
}