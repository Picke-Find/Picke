package com.picke.presentation.ui.my.setting.model

import com.picke.presentation.ui.my.setting.policy.model.PolicyDocument

sealed interface SettingUiEvent {

    data object NavigateBack : SettingUiEvent

    data object NavigateToSettingAlarm : SettingUiEvent

    data object NavigateToWithdraw : SettingUiEvent

    data object NavigateToLogin : SettingUiEvent

    data class OpenPolicy(val document: PolicyDocument) : SettingUiEvent

    data object ShowActionFailedToast : SettingUiEvent
}