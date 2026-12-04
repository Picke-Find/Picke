package com.picke.presentation.ui.my.discussion.model

internal sealed interface DiscussionHistoryMutation {

    data object HistoriesLoaded : DiscussionHistoryMutation
}