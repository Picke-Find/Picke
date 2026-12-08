package com.picke.presentation.ui.classroom

import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.picke.presentation.navigation.AppRoute
import com.picke.presentation.navigation.BottomNavItem
import com.picke.presentation.navigation.TabScreen
import com.picke.presentation.ui.classroom.classdetail.ClassDetailScreen
import com.picke.presentation.ui.classroom.classjoin.ClassJoinScreen
import com.picke.presentation.ui.classroom.myclass.MyClassScreen

fun NavGraphBuilder.classGraph(
    onNavigateBack: () -> Unit,
    onNavigateToTicket: () -> Unit,
    onNavigateToTicketRegister: () -> Unit,
    onNavigateToClassJoin: () -> Unit,
    onNavigateToClassDetailAfterJoin: (Long) -> Unit,
    onNavigateToMyClass: () -> Unit,
    onNavigateToClassDetail: (Long) -> Unit,
    onTabClick: (BottomNavItem) -> Unit
) {
    composable<AppRoute.Class> {
        ClassScreen(
            onNavigateBack = dropUnlessResumed { onNavigateBack() },
            onNavigateToTicket = onNavigateToTicket,
            onNavigateToTicketRegister = onNavigateToTicketRegister,
            onNavigateToClassJoin = onNavigateToClassJoin,
            onNavigateToMyClass = onNavigateToMyClass
        )
    }

    composable<AppRoute.ClassJoin> {
        ClassJoinScreen(
            onNavigateBack = dropUnlessResumed { onNavigateBack() },
            onNavigateToClassDetail = onNavigateToClassDetailAfterJoin
        )
    }

    composable<AppRoute.MyClass> { backStackEntry ->
        TabScreen(
            backStackEntry = backStackEntry,
            onTabClick = onTabClick
        ) { contentModifier ->
            MyClassScreen(
                onNavigateBack = dropUnlessResumed { onNavigateBack() },
                onNavigateToClassDetail = onNavigateToClassDetail,
                modifier = contentModifier
            )
        }
    }

    composable<AppRoute.ClassDetail> { backStackEntry ->
        TabScreen(
            backStackEntry = backStackEntry,
            onTabClick = onTabClick
        ) { contentModifier ->
            ClassDetailScreen(
                onNavigateBack = dropUnlessResumed { onNavigateBack() },
                modifier = contentModifier
            )
        }
    }
}