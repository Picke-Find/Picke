package com.picke.presentation.ui.my.noticeevent.model

sealed interface NoticeEventUiAction {

    sealed interface StateOnly : NoticeEventUiAction

    sealed interface SideEffectOnly : NoticeEventUiAction

    data object BackClick : SideEffectOnly

    data class TabSelect(val tab: NoticeEventTab) : StateOnly

    data object Refresh : NoticeEventUiAction

    data class NoticeEventClick(val item: NoticeEventUiModel) : SideEffectOnly
}