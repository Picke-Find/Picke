package com.picke.presentation.ui.my.setting.model

internal sealed interface SettingMutation {

    sealed interface RequestFinished : SettingMutation

    data object RequestFailed : RequestFinished
}