package com.picke.presentation.ui.my.noticeevent.model

sealed interface NoticeEventUiEvent {

    data object NavigateBack : NoticeEventUiEvent
}