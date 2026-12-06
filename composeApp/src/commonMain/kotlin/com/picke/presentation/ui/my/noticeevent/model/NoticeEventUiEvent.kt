package com.picke.presentation.ui.my.noticeevent.model

sealed interface NoticeEventUiEvent {

    data object NavigateBack : NoticeEventUiEvent

    data class NavigateToNoticeEventDetail(
        val tab: NoticeEventTab,
        val notificationId: Long
    ) : NoticeEventUiEvent
}