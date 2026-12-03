package com.picke.presentation.ui.my.setting.withdraw.model

sealed interface WithdrawUiEvent {

    data object NavigateBack : WithdrawUiEvent

    data object NavigateToLogin : WithdrawUiEvent

    data object ShowReasonRequiredToast : WithdrawUiEvent

    data object ShowActionFailedToast : WithdrawUiEvent
}