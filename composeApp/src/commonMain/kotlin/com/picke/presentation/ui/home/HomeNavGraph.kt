package com.picke.presentation.ui.home

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.picke.presentation.navigation.AppRoute

fun NavGraphBuilder.homeGraph() {
    composable(AppRoute.Home.route) {
        HomeScreen()
    }
}