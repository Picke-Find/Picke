package com.picke.presentation.ui.my.model

sealed interface MyUiAction {

    sealed interface SideEffectOnly : MyUiAction

    data object SettingClick : SideEffectOnly

    data object CreditClick : SideEffectOnly

    data object DiscussionHistoryClick : SideEffectOnly

    data object ContentHistoryClick : SideEffectOnly

    data object Refresh : MyUiAction
}