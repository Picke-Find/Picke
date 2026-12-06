package com.picke.presentation.ui.my.noticeevent

import com.picke.presentation.ui.my.noticeevent.model.NoticeEventMutation
import com.picke.presentation.ui.my.noticeevent.model.NoticeEventUiAction
import com.picke.presentation.ui.my.noticeevent.model.NoticeEventUiState

internal fun reduce(
    state: NoticeEventUiState,
    action: NoticeEventUiAction
): NoticeEventUiState = when (action) {
    is NoticeEventUiAction.SideEffectOnly -> state

    is NoticeEventUiAction.TabSelect -> state.copy(selectedTab = action.tab)

    NoticeEventUiAction.Refresh -> if (!state.isRefreshing) state.copy(isRefreshing = true) else state
}

internal fun reduce(
    state: NoticeEventUiState,
    mutation: NoticeEventMutation
): NoticeEventUiState = when (mutation) {
    NoticeEventMutation.NoticeEventsLoaded -> state.copy(isRefreshing = false)
}