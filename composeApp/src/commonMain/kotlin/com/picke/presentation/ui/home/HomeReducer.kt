package com.picke.presentation.ui.home

import com.picke.presentation.ui.home.model.HomeMutation
import com.picke.presentation.ui.home.model.HomeUiAction
import com.picke.presentation.ui.home.model.HomeUiState

internal fun reduce(state: HomeUiState, action: HomeUiAction): HomeUiState = when (action) {
    is HomeUiAction.SideEffectOnly -> state

    HomeUiAction.Refresh -> if (state.isRefreshing) state else state.copy(isRefreshing = true)

    HomeUiAction.AttendanceSheetDismiss -> state.copy(attendance = null)
}

internal fun reduce(state: HomeUiState, mutation: HomeMutation): HomeUiState = when (mutation) {
    is HomeMutation.HomeLoaded -> {
        state.copy(
            isLoading = false,
            isRefreshing = false,
            editorPicks = mutation.editorPicks,
            trendingBattles = mutation.trendingBattles,
            bestBattles = mutation.bestBattles,
            bestComments = mutation.bestComments,
            newBattles = mutation.newBattles
        )
    }

    HomeMutation.HomeLoadFailed -> state.copy(isLoading = false, isRefreshing = false)

    is HomeMutation.AlarmStatusLoaded -> state.copy(hasNewNotice = mutation.hasNewNotice)

    is HomeMutation.AttendanceLoaded -> state.copy(attendance = mutation.attendance)
}