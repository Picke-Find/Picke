package com.picke.presentation.ui.classroom

import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.picke.presentation.navigation.AppRoute

fun NavGraphBuilder.classGraph(
    onNavigateBack: () -> Unit,
    onNavigateToTicket: () -> Unit,
    onNavigateToTicketRegister: () -> Unit
) {
    composable<AppRoute.Class> {
        ClassScreen(
            onNavigateBack = dropUnlessResumed { onNavigateBack() },
            onNavigateToTicket = onNavigateToTicket,
            onNavigateToTicketRegister = onNavigateToTicketRegister
        )
    }
}