package com.picke.presentation.ui.my.setting.alarm.model

sealed interface SettingAlarmUiAction {

    sealed interface SideEffectOnly : SettingAlarmUiAction

    data object BackClick : SideEffectOnly

    data class SettingToggle(
        val setting: NotificationSetting,
        val isEnabled: Boolean
    ) : SettingAlarmUiAction

    data class NotificationPermissionResultReceive(val isGranted: Boolean) : SettingAlarmUiAction
}