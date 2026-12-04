package com.picke.presentation.ui.my.setting.withdraw.model

internal sealed interface WithdrawMutation {

    sealed interface RequestFinished : WithdrawMutation

    data object RequestFailed : RequestFinished

    data class NicknameLoaded(val nickname: String) : WithdrawMutation

    data object NicknameLoadFailed : WithdrawMutation
}