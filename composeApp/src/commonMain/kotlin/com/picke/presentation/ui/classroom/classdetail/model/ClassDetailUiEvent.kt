package com.picke.presentation.ui.classroom.classdetail.model

sealed interface ClassDetailUiEvent {

    data object NavigateBack : ClassDetailUiEvent

    data class NavigateToClassMember(val classId: Long) : ClassDetailUiEvent

    data class NavigateToClassEdit(val classId: Long) : ClassDetailUiEvent

    data class NavigateToClassPreVote(val classId: Long) : ClassDetailUiEvent

    data class NavigateToScenario(
        val battleId: Long,
        val classId: Long
    ) : ClassDetailUiEvent

    data class NavigateToClassDebate(val classId: Long) : ClassDetailUiEvent

    data class NavigateToClassPostVote(val classId: Long) : ClassDetailUiEvent

    data class NavigateToClassVoteResult(val classId: Long) : ClassDetailUiEvent

    data class NavigateToClassPerspective(
        val battleId: Long,
        val classId: Long
    ) : ClassDetailUiEvent

    data class NavigateToClassResult(val classId: Long) : ClassDetailUiEvent

    data class NavigateToClassShare(val classId: Long) : ClassDetailUiEvent

    data object ShowLoadFailedToast : ClassDetailUiEvent

    data object ShowActionFailedToast : ClassDetailUiEvent

    data object ShowClassClosedToast : ClassDetailUiEvent

    data object ShowBattleClosedToast : ClassDetailUiEvent

    data object ShowNotParticipatingToast : ClassDetailUiEvent
}