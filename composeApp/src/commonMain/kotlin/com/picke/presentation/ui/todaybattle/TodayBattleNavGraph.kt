package com.picke.presentation.ui.todaybattle

import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.picke.presentation.navigation.AppRoute

fun NavGraphBuilder.todayBattleGraph(
    onNavigateBack: () -> Unit,
    onNavigateToScenario: (Long) -> Unit,
    onNavigateToBattle: (Long) -> Unit
) {
    composable<AppRoute.TodayBattle> {
        TodayBattleScreen(
            onNavigateBack = dropUnlessResumed { onNavigateBack() },
            onNavigateToScenario = onNavigateToScenario,
            onNavigateToBattle = onNavigateToBattle
        )
    }
}