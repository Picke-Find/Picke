package com.picke.presentation.ui.alarm

import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.picke.presentation.navigation.AppRoute

fun NavGraphBuilder.alarmGraph(navController: NavController) {
    composable(AppRoute.Alarm.route) {
        AlarmScreen(onNavigateBack = dropUnlessResumed { navController.popBackStack() })
    }
}