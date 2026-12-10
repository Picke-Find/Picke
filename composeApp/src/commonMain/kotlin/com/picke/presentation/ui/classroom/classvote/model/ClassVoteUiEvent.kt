package com.picke.presentation.ui.classroom.classvote.model

sealed interface ClassVoteUiEvent {

    data object NavigateBack : ClassVoteUiEvent

    data class NavigateToScenario(
        val battleId: Long,
        val classId: Long
    ) : ClassVoteUiEvent

    data class NavigateToClassDebate(val classId: Long) : ClassVoteUiEvent

    data class NavigateToPerspective(
        val battleId: Long,
        val classId: Long
    ) : ClassVoteUiEvent

    data object ShowLoadFailedToast : ClassVoteUiEvent

    data object ShowActionFailedToast : ClassVoteUiEvent
}