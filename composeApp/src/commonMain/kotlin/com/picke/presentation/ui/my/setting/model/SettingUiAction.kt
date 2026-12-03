package com.picke.presentation.ui.my.setting.model

import com.picke.presentation.ui.my.setting.policy.model.PolicyDocument

sealed interface SettingUiAction {

    data object BackClick : SettingUiAction

    data class PolicyClick(val document: PolicyDocument) : SettingUiAction
}