package com.picke.presentation.ui.classroom.classcreate.model

sealed interface ClassCreateUiEvent {

    data object NavigateBack : ClassCreateUiEvent

    data class NavigateToBattlePreview(val battleId: Long) : ClassCreateUiEvent

    data class NavigateToClassShare(val classId: Long) : ClassCreateUiEvent

    data object ShowLoadFailedToast : ClassCreateUiEvent

    data object ShowTopicSuggestLimitToast : ClassCreateUiEvent
}