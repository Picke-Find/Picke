package com.picke.presentation.ui.my.content.model

sealed interface ContentHistoryUiEvent {

    data object NavigateBack : ContentHistoryUiEvent

    data class NavigateToComment(val perspectiveId: Long) : ContentHistoryUiEvent
}