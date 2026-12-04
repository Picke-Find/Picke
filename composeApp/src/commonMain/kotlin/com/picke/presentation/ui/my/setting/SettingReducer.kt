package com.picke.presentation.ui.my.setting

import com.picke.presentation.ui.my.setting.model.SettingMutation
import com.picke.presentation.ui.my.setting.model.SettingUiAction
import com.picke.presentation.ui.my.setting.model.SettingUiState

internal fun reduce(state: SettingUiState, action: SettingUiAction): SettingUiState = when (action) {
    is SettingUiAction.SideEffectOnly -> state

    SettingUiAction.LogoutClick -> state.copy(isLogoutDialogVisible = true)

    SettingUiAction.LogoutConfirm -> if (state.isRequesting) state else state.copy(isLogoutDialogVisible = false, isRequesting = true)

    SettingUiAction.LogoutDismiss -> state.copy(isLogoutDialogVisible = false)
}

internal fun reduce(state: SettingUiState, mutation: SettingMutation): SettingUiState {
    val reduced = when (mutation) {
        SettingMutation.RequestFailed -> state
    }
    return if (mutation is SettingMutation.RequestFinished) reduced.copy(isRequesting = false) else reduced
}