package com.picke.presentation.ui.my.setting.alarm.model

internal sealed interface SettingAlarmMutation {

    sealed interface RequestFinished : SettingAlarmMutation

    data class NotificationSettingsLoaded(val settings: NotificationSettingsUiModel) :
        SettingAlarmMutation

    data object NotificationSettingsLoadFailed : SettingAlarmMutation

    data class NotificationSettingsUpdated(val settings: NotificationSettingsUiModel) :
        RequestFinished

    data class NotificationSettingsUpdateFailed(val previousSettings: NotificationSettingsUiModel) :
        RequestFinished

    data class NotificationPermissionRequired(
        val setting: NotificationSetting,
        val previousSettings: NotificationSettingsUiModel
    ) : RequestFinished
}