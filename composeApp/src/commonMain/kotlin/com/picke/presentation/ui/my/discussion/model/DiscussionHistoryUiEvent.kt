package com.picke.presentation.ui.my.discussion.model

sealed interface DiscussionHistoryUiEvent {

    data object NavigateBack : DiscussionHistoryUiEvent

    data class NavigateToPerspective(val battleId: Long) : DiscussionHistoryUiEvent
}