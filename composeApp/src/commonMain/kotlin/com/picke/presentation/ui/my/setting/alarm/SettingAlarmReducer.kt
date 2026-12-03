package com.picke.presentation.ui.my.setting.alarm

import com.picke.presentation.ui.my.setting.alarm.model.SettingAlarmMutation
import com.picke.presentation.ui.my.setting.alarm.model.SettingAlarmUiState

internal fun reduce(
    state: SettingAlarmUiState,
    mutation: SettingAlarmMutation
): SettingAlarmUiState = when (mutation) {
    is SettingAlarmMutation.NotificationSettingsLoaded -> {
        state.copy(isLoading = false, settings = mutation.settings)
    }

    SettingAlarmMutation.NotificationSettingsLoadFailed -> state.copy(isLoading = false)
}