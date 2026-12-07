package com.picke.presentation.ui.my.model

sealed interface MyUiEvent {

    data object NavigateToAlarm : MyUiEvent

    data object NavigateToSetting : MyUiEvent

    data object NavigateToPoint : MyUiEvent

    data object NavigateToPhilosopherType : MyUiEvent

    data object NavigateToDiscussionHistory : MyUiEvent

    data object NavigateToContentHistory : MyUiEvent

    data object NavigateToNoticeEvent : MyUiEvent

    data object NavigateToTicket : MyUiEvent

    data object ShowLoadFailedToast : MyUiEvent
}