package com.picke.presentation.ui.my.discussion

import com.picke.presentation.ui.my.discussion.model.DiscussionHistoryMutation
import com.picke.presentation.ui.my.discussion.model.DiscussionHistoryUiAction
import com.picke.presentation.ui.my.discussion.model.DiscussionHistoryUiState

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