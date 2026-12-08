package com.picke.presentation.ui.alarm.model

sealed interface AlarmUiEvent {

    data object NavigateBack : AlarmUiEvent

    data class NavigateToBattle(val battleId: Long) : AlarmUiEvent

    data class NavigateToComment(
        val perspectiveId: Long,
        val commentId: Long?
    ) : AlarmUiEvent

    data object NavigateToTodayBattle : AlarmUiEvent

    data object NavigateToPoint : AlarmUiEvent

    data class NavigateToNoticeEventDetail(
        val category: AlarmCategory,
        val notificationId: Long
    ) : AlarmUiEvent

    data object ShowActionFailedToast : AlarmUiEvent
}