package com.picke.presentation.ui.todaybattle

import com.picke.presentation.ui.todaybattle.model.TodayBattleMutation
import com.picke.presentation.ui.todaybattle.model.TodayBattleUiAction
import com.picke.presentation.ui.todaybattle.model.TodayBattleUiState

internal fun reduce(state: TodayBattleUiState, action: TodayBattleUiAction): TodayBattleUiState =
    when (action) {
        is TodayBattleUiAction.SideEffectOnly -> state

        is TodayBattleUiAction.OptionSelect -> state.copy(selectedOptionId = action.optionId)

        TodayBattleUiAction.EnterClick -> {
            if (state.isEnterEnabled) state.copy(isRequesting = true) else state
        }
    }

internal fun reduce(state: TodayBattleUiState, mutation: TodayBattleMutation): TodayBattleUiState {
    val reduced = when (mutation) {
        TodayBattleMutation.RequestFailed -> state

        is TodayBattleMutation.TodayBattlesLoaded -> {
            state.copy(isLoading = false, todayBattles = mutation.todayBattles)
        }

        TodayBattleMutation.TodayBattlesLoadFailed -> {
            state.copy(isLoading = false, todayBattles = null)
        }
    }
    return if (mutation is TodayBattleMutation.RequestFinished) reduced.copy(isRequesting = false) else reduced
}