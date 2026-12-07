package com.picke.presentation.ui.my.model

sealed interface MyUiAction {

    sealed interface SideEffectOnly : MyUiAction

    data object AlarmClick : SideEffectOnly

    data object SettingClick : SideEffectOnly

    data object PointClick : SideEffectOnly

    data object PhilosopherTypeClick : SideEffectOnly

    data object DiscussionHistoryClick : SideEffectOnly

    data object ContentHistoryClick : SideEffectOnly

    data object NoticeEventClick : SideEffectOnly

    data object TicketClick : SideEffectOnly

    data object Refresh : MyUiAction
}