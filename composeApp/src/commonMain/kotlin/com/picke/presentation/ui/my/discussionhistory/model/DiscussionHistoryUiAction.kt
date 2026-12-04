package com.picke.presentation.ui.my.discussionhistory.model

sealed interface DiscussionHistoryUiAction {

    sealed interface SideEffectOnly : DiscussionHistoryUiAction

    data object BackClick : SideEffectOnly

    data object Refresh : DiscussionHistoryUiAction

    data class HistoryClick(val battleId: Long) : SideEffectOnly
}