package com.picke.presentation.ui.my.discussionhistory

import com.picke.presentation.ui.my.discussionhistory.model.DiscussionHistoryMutation
import com.picke.presentation.ui.my.discussionhistory.model.DiscussionHistoryUiAction
import com.picke.presentation.ui.my.discussionhistory.model.DiscussionHistoryUiState

internal fun reduce(
    state: DiscussionHistoryUiState,
    action: DiscussionHistoryUiAction
): DiscussionHistoryUiState = when (action) {
    is DiscussionHistoryUiAction.SideEffectOnly -> state

    DiscussionHistoryUiAction.Refresh -> if (!state.isRefreshing) state.copy(isRefreshing = true) else state
}

internal fun reduce(
    state: DiscussionHistoryUiState,
    mutation: DiscussionHistoryMutation
): DiscussionHistoryUiState = when (mutation) {
    DiscussionHistoryMutation.HistoriesLoaded -> state.copy(isRefreshing = false)
}