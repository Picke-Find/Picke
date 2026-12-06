package com.picke.presentation.ui.my.noticeevent.model

internal sealed interface NoticeEventMutation {

    data object NoticeEventsLoaded : NoticeEventMutation
}