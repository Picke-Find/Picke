package com.picke.presentation

import com.picke.presentation.model.AppMutation
import com.picke.presentation.model.AppUiAction
import com.picke.presentation.model.AppUiState

internal fun reduce(state: AppUiState, action: AppUiAction): AppUiState = when (action) {
    is AppUiAction.SideEffectOnly -> state

    AppUiAction.NotificationPermissionAgreeClick -> state.copy(isNotificationPermissionSheetVisible = false)

    AppUiAction.NotificationPermissionSheetDismiss -> {
        state.copy(isNotificationPermissionSheetVisible = false)
    }
}

internal fun reduce(state: AppUiState, mutation: AppMutation): AppUiState = when (mutation) {
    AppMutation.NotificationPermissionNotAsked -> state.copy(isNotificationPermissionSheetVisible = true)
}