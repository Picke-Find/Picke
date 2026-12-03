package com.picke.presentation.ui.explore

import com.picke.presentation.ui.explore.model.ExploreMutation
import com.picke.presentation.ui.explore.model.ExploreUiAction
import com.picke.presentation.ui.explore.model.ExploreUiState

internal fun reduce(state: ExploreUiState, action: ExploreUiAction): ExploreUiState = when (action) {
    is ExploreUiAction.SideEffectOnly -> state

    is ExploreUiAction.CategorySelect -> state.copy(selectedCategory = action.category)

    is ExploreUiAction.SortSelect -> state.copy(sort = action.sort)

    ExploreUiAction.Refresh -> if (state.isRefreshEnabled) state.copy(isRefreshing = true) else state
}

internal fun reduce(state: ExploreUiState, mutation: ExploreMutation): ExploreUiState = when (mutation) {
    is ExploreMutation.AlarmStatusLoaded -> state.copy(hasNewNotice = mutation.hasNewNotice)

    ExploreMutation.BattlesLoaded -> state.copy(isRefreshing = false)
}