package com.picke.presentation.ui.my.contenthistory

import com.picke.presentation.ui.my.contenthistory.model.ContentHistoryMutation
import com.picke.presentation.ui.my.contenthistory.model.ContentHistoryUiAction
import com.picke.presentation.ui.my.contenthistory.model.ContentHistoryUiState

internal fun reduce(
    state: ContentHistoryUiState,
    action: ContentHistoryUiAction
): ContentHistoryUiState = when (action) {
    is ContentHistoryUiAction.SideEffectOnly -> state

    is ContentHistoryUiAction.TabSelect -> state.copy(selectedTab = action.tab)

    ContentHistoryUiAction.Refresh -> if (!state.isRefreshing) state.copy(isRefreshing = true) else state
}

internal fun reduce(
    state: ContentHistoryUiState,
    mutation: ContentHistoryMutation
): ContentHistoryUiState = when (mutation) {
    ContentHistoryMutation.HistoriesLoaded -> state.copy(isRefreshing = false)
}