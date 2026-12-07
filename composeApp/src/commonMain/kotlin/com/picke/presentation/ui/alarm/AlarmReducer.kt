package com.picke.presentation.ui.alarm

import com.picke.presentation.ui.alarm.model.AlarmMutation
import com.picke.presentation.ui.alarm.model.AlarmUiAction
import com.picke.presentation.ui.alarm.model.AlarmUiState

internal fun reduce(state: AlarmUiState, action: AlarmUiAction): AlarmUiState = when (action) {
    is AlarmUiAction.SideEffectOnly -> state

    AlarmUiAction.ReadAllClick -> {
        if (state.isReadAllEnabled) state.copy(isRequesting = true, hasUnread = false) else state
    }

    is AlarmUiAction.CategorySelect -> state.copy(selectedCategory = action.category)
}

internal fun reduce(state: AlarmUiState, mutation: AlarmMutation): AlarmUiState {
    val reduced = when (mutation) {
        is AlarmMutation.AlarmStatusLoaded -> state.copy(hasUnread = mutation.hasUnread)

        AlarmMutation.AllAlarmsRead -> state

        is AlarmMutation.AllAlarmsReadFailed -> state.copy(hasUnread = mutation.previousHasUnread)
    }
    return if (mutation is AlarmMutation.RequestFinished) reduced.copy(isRequesting = false) else reduced
}