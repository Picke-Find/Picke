package com.picke.presentation.ui.my.setting.alarm.model

sealed interface SettingAlarmUiEvent {

    data object NavigateBack : SettingAlarmUiEvent

    data object RequestNotificationPermission : SettingAlarmUiEvent

    data object ShowLoadFailedToast : SettingAlarmUiEvent

    data object ShowActionFailedToast : SettingAlarmUiEvent
}