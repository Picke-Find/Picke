package com.picke.presentation.ui.my.noticeevent.noticeeventdetail.model

import com.picke.presentation.ui.my.noticeevent.model.NoticeEventTab

sealed interface NoticeEventDetailUiEvent {

    data object NavigateBack : NoticeEventDetailUiEvent

    data class NavigateToNoticeEvent(val tab: NoticeEventTab) : NoticeEventDetailUiEvent

    data object ShowLoadFailedToast : NoticeEventDetailUiEvent
}