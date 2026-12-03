package com.picke.presentation.ui.my.setting.alarm.model

sealed interface SettingAlarmUiAction {

    data object BackClick : SettingAlarmUiAction
}