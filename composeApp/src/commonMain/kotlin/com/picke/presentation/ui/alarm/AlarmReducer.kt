package com.picke.presentation.ui.alarm

import com.picke.presentation.ui.alarm.model.AlarmUiAction
import com.picke.presentation.ui.alarm.model.AlarmUiState

internal fun reduce(state: AlarmUiState, action: AlarmUiAction): AlarmUiState = when (action) {
    is AlarmUiAction.SideEffectOnly -> state

    is AlarmUiAction.CategorySelect -> state.copy(selectedCategory = action.category)
}