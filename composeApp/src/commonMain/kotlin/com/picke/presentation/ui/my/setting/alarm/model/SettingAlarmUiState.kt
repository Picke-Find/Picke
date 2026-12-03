package com.picke.presentation.ui.my.setting.alarm.model

data class SettingAlarmUiState(
    val isLoading: Boolean = true,
    val isRequesting: Boolean = false,
    val settings: NotificationSettingsUiModel? = null,
    val pendingPermissionSetting: NotificationSetting? = null
) {
    internal val isToggleEnabled: Boolean
        get() = settings != null && !isRequesting
}