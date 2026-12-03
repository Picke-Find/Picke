package com.picke.presentation.ui.my.setting.alarm

import com.picke.presentation.ui.my.setting.alarm.model.SettingAlarmMutation
import com.picke.presentation.ui.my.setting.alarm.model.SettingAlarmUiAction
import com.picke.presentation.ui.my.setting.alarm.model.SettingAlarmUiState

internal fun reduce(state: SettingAlarmUiState, action: SettingAlarmUiAction): SettingAlarmUiState =
    when (action) {
        is SettingAlarmUiAction.SideEffectOnly -> state

        is SettingAlarmUiAction.SettingToggle -> {
            val settings = state.settings
            if (settings != null && state.isToggleEnabled) {
                state.copy(
                    isRequesting = true,
                    settings = settings.withEnabled(action.setting, action.isEnabled)
                )
            } else {
                state
            }
        }
    }

internal fun reduce(
    state: SettingAlarmUiState,
    mutation: SettingAlarmMutation
): SettingAlarmUiState {
    val reduced = when (mutation) {
        is SettingAlarmMutation.NotificationSettingsLoaded -> {
            state.copy(isLoading = false, settings = mutation.settings)
        }

        SettingAlarmMutation.NotificationSettingsLoadFailed -> state.copy(isLoading = false)

        is SettingAlarmMutation.NotificationSettingsUpdated -> state.copy(settings = mutation.settings)

        is SettingAlarmMutation.NotificationSettingsUpdateFailed -> state.copy(settings = mutation.previousSettings)
    }
    return if (mutation is SettingAlarmMutation.RequestFinished) reduced.copy(isRequesting = false) else reduced
}