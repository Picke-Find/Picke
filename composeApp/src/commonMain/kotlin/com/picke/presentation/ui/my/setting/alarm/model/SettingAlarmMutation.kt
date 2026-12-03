package com.picke.presentation.ui.my.setting.alarm.model

internal sealed interface SettingAlarmMutation {

    data class NotificationSettingsLoaded(val settings: NotificationSettingsUiModel) :
        SettingAlarmMutation

    data object NotificationSettingsLoadFailed : SettingAlarmMutation
}