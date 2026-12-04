package com.picke.presentation.ui.my.contenthistory.model

sealed interface ContentHistoryUiAction {

    sealed interface StateOnly : ContentHistoryUiAction

    sealed interface SideEffectOnly : ContentHistoryUiAction

    data object BackClick : SideEffectOnly

    data class TabSelect(val tab: ContentHistoryTab) : StateOnly

    data object Refresh : ContentHistoryUiAction

    data class HistoryClick(val perspectiveId: Long) : SideEffectOnly
}