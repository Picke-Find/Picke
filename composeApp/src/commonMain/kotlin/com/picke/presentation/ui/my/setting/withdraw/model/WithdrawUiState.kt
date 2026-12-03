package com.picke.presentation.ui.my.setting.withdraw.model

data class WithdrawUiState(
    val isLoading: Boolean = true,
    val nickname: String? = null,
    val selectedReason: WithdrawalReason? = null,
    val isConfirmDialogVisible: Boolean = false,
    val isRequesting: Boolean = false
) {
    internal val isWithdrawEnabled: Boolean
        get() = selectedReason != null && !isRequesting
}