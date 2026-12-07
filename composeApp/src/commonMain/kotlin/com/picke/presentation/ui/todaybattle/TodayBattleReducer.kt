package com.picke.presentation.ui.todaybattle

import com.picke.presentation.ui.todaybattle.model.TodayBattleMutation
import com.picke.presentation.ui.todaybattle.model.TodayBattleUiState

internal fun reduce(state: TodayBattleUiState, mutation: TodayBattleMutation): TodayBattleUiState =
    when (mutation) {
        is TodayBattleMutation.TodayBattlesLoaded -> {
            state.copy(isLoading = false, todayBattles = mutation.todayBattles)
        }

        TodayBattleMutation.TodayBattlesLoadFailed -> {
            state.copy(isLoading = false, todayBattles = null)
        }
    }