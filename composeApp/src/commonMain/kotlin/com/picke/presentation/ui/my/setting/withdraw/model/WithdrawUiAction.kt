package com.picke.presentation.ui.my.setting.withdraw.model

sealed interface WithdrawUiAction {

    sealed interface StateOnly : WithdrawUiAction

    sealed interface SideEffectOnly : WithdrawUiAction

    data class ReasonSelect(val reason: WithdrawalReason) : StateOnly

    data object SubmitClick : WithdrawUiAction

    data object ReturnClick : SideEffectOnly

    data object WithdrawConfirm : WithdrawUiAction

    data object WithdrawDismiss : StateOnly
}