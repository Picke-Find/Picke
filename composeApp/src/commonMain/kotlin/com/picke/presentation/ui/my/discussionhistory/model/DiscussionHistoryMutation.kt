package com.picke.presentation.ui.my.discussionhistory.model

internal sealed interface DiscussionHistoryMutation {

    data object HistoriesLoaded : DiscussionHistoryMutation
}