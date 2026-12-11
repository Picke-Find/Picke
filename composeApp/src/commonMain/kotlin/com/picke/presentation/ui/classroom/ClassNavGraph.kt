package com.picke.presentation.ui.classroom

import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.picke.presentation.navigation.AppRoute
import com.picke.presentation.navigation.BottomNavItem
import com.picke.presentation.navigation.TabScreen
import com.picke.presentation.ui.classroom.classbattlepreview.ClassBattlePreviewScreen
import com.picke.presentation.ui.classroom.classcreate.ClassCreateScreen
import com.picke.presentation.ui.classroom.classdebate.ClassDebateScreen
import com.picke.presentation.ui.classroom.classdetail.ClassDetailScreen
import com.picke.presentation.ui.classroom.classedit.ClassEditScreen
import com.picke.presentation.ui.classroom.classjoin.ClassJoinScreen
import com.picke.presentation.ui.classroom.classmember.ClassMemberScreen
import com.picke.presentation.ui.classroom.classmyopinion.ClassMyOpinionScreen
import com.picke.presentation.ui.classroom.classresult.ClassResultScreen
import com.picke.presentation.ui.classroom.classshare.ClassShareScreen
import com.picke.presentation.ui.classroom.classvote.ClassVoteScreen
import com.picke.presentation.ui.classroom.classvote.model.ClassVoteType
import com.picke.presentation.ui.classroom.myclass.MyClassScreen

fun NavGraphBuilder.classGraph(
    onNavigateBack: () -> Unit,
    onNavigateToTicket: () -> Unit,
    onNavigateToTicketRegister: () -> Unit,
    onNavigateToClassJoin: () -> Unit,
    onNavigateToClassDetailAfterJoin: (Long) -> Unit,
    onNavigateToMyClass: () -> Unit,
    onNavigateToClassCreate: () -> Unit,
    onNavigateToClassBattlePreview: (Long) -> Unit,
    onNavigateToClassShareAfterCreate: (Long) -> Unit,
    onNavigateToClassDetail: (Long) -> Unit,
    onNavigateToClassEdit: (Long) -> Unit,
    onNavigateToClassMember: (Long) -> Unit,
    onNavigateToClassPreVote: (Long) -> Unit,
    onNavigateToScenario: (battleId: Long, classId: Long) -> Unit,
    onNavigateToClassDebate: (Long) -> Unit,
    onNavigateToClassPostVote: (Long) -> Unit,
    onNavigateToClassVoteResult: (Long) -> Unit,
    onNavigateToClassResult: (Long) -> Unit,
    onNavigateToClassMyOpinion: (Long) -> Unit,
    onNavigateToClassShare: (Long) -> Unit,
    onNavigateToMyClassAfterShare: () -> Unit,
    onNavigateToScenarioAfterVote: (battleId: Long, classId: Long) -> Unit,
    onNavigateToClassDebateAfterVote: (Long) -> Unit,
    onNavigateToClassPostVoteAfterDebate: (Long) -> Unit,
    onNavigateToClassPerspectiveAfterVote: (battleId: Long, classId: Long) -> Unit,
    onNavigateToClassPerspective: (battleId: Long, classId: Long) -> Unit,
    onTabClick: (BottomNavItem) -> Unit
) {
    composable<AppRoute.Class> {
        ClassScreen(
            onNavigateBack = dropUnlessResumed { onNavigateBack() },
            onNavigateToTicket = onNavigateToTicket,
            onNavigateToTicketRegister = onNavigateToTicketRegister,
            onNavigateToClassJoin = onNavigateToClassJoin,
            onNavigateToMyClass = onNavigateToMyClass,
            onNavigateToClassCreate = onNavigateToClassCreate
        )
    }

    composable<AppRoute.ClassCreate> {
        ClassCreateScreen(
            onNavigateBack = dropUnlessResumed { onNavigateBack() },
            onNavigateToClassBattlePreview = onNavigateToClassBattlePreview,
            onNavigateToClassShare = onNavigateToClassShareAfterCreate
        )
    }

    composable<AppRoute.ClassBattlePreview> {
        ClassBattlePreviewScreen(onNavigateBack = dropUnlessResumed { onNavigateBack() })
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
                onNavigateToClassEdit = onNavigateToClassEdit,
                onNavigateToClassShare = onNavigateToClassShare,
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
                onNavigateToClassEdit = onNavigateToClassEdit,
                onNavigateToClassMember = onNavigateToClassMember,
                onNavigateToClassPreVote = onNavigateToClassPreVote,
                onNavigateToScenario = onNavigateToScenario,
                onNavigateToClassDebate = onNavigateToClassDebate,
                onNavigateToClassPostVote = onNavigateToClassPostVote,
                onNavigateToClassVoteResult = onNavigateToClassVoteResult,
                onNavigateToClassPerspective = onNavigateToClassPerspective,
                onNavigateToClassResult = onNavigateToClassResult,
                onNavigateToClassShare = onNavigateToClassShare,
                modifier = contentModifier
            )
        }
    }

    composable<AppRoute.ClassEdit> {
        ClassEditScreen(onNavigateBack = dropUnlessResumed { onNavigateBack() })
    }

    composable<AppRoute.ClassMember> { backStackEntry ->
        TabScreen(
            backStackEntry = backStackEntry,
            onTabClick = onTabClick
        ) { contentModifier ->
            ClassMemberScreen(
                onNavigateBack = dropUnlessResumed { onNavigateBack() },
                modifier = contentModifier
            )
        }
    }

    composable<AppRoute.ClassShare> {
        ClassShareScreen(
            onNavigateBack = dropUnlessResumed { onNavigateBack() },
            onNavigateToMyClass = dropUnlessResumed { onNavigateToMyClassAfterShare() }
        )
    }

    composable<AppRoute.ClassDebate> {
        ClassDebateScreen(
            onNavigateBack = dropUnlessResumed { onNavigateBack() },
            onNavigateToClassPostVote = onNavigateToClassPostVoteAfterDebate
        )
    }

    composable<AppRoute.ClassPreVote> {
        ClassVoteScreen(
            classVoteType = ClassVoteType.PRE,
            onNavigateBack = dropUnlessResumed { onNavigateBack() },
            onNavigateToScenario = onNavigateToScenarioAfterVote,
            onNavigateToClassDebate = onNavigateToClassDebateAfterVote,
            onNavigateToPerspective = onNavigateToClassPerspectiveAfterVote
        )
    }

    composable<AppRoute.ClassPostVote> {
        ClassVoteScreen(
            classVoteType = ClassVoteType.POST,
            onNavigateBack = dropUnlessResumed { onNavigateBack() },
            onNavigateToScenario = onNavigateToScenarioAfterVote,
            onNavigateToClassDebate = onNavigateToClassDebateAfterVote,
            onNavigateToPerspective = onNavigateToClassPerspectiveAfterVote
        )
    }

    composable<AppRoute.ClassVoteResult> {
        ClassVoteScreen(
            classVoteType = ClassVoteType.RESULT,
            onNavigateBack = dropUnlessResumed { onNavigateBack() },
            onNavigateToScenario = onNavigateToScenarioAfterVote,
            onNavigateToClassDebate = onNavigateToClassDebateAfterVote,
            onNavigateToPerspective = onNavigateToClassPerspective
        )
    }

    composable<AppRoute.ClassResult> { backStackEntry ->
        TabScreen(
            backStackEntry = backStackEntry,
            onTabClick = onTabClick
        ) { contentModifier ->
            ClassResultScreen(
                onNavigateBack = dropUnlessResumed { onNavigateBack() },
                onNavigateToClassMyOpinion = onNavigateToClassMyOpinion,
                modifier = contentModifier
            )
        }
    }

    composable<AppRoute.ClassMyOpinion> { backStackEntry ->
        TabScreen(
            backStackEntry = backStackEntry,
            onTabClick = onTabClick
        ) { contentModifier ->
            ClassMyOpinionScreen(
                onNavigateBack = dropUnlessResumed { onNavigateBack() },
                modifier = contentModifier
            )
        }
    }
}