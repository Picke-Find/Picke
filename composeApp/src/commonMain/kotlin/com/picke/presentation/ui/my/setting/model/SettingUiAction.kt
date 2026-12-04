package com.picke.presentation.ui.my.setting.model

import com.picke.presentation.ui.my.setting.policy.model.PolicyDocument

sealed interface SettingUiAction {

    sealed interface StateOnly : SettingUiAction

    sealed interface SideEffectOnly : SettingUiAction

    data object BackClick : SideEffectOnly

    data object AlarmSettingClick : SideEffectOnly

    data class PolicyClick(val document: PolicyDocument) : SideEffectOnly

    data object WithdrawClick : SideEffectOnly

    data object LogoutClick : StateOnly

    data object LogoutConfirm : SettingUiAction

    data object LogoutDismiss : StateOnly
}