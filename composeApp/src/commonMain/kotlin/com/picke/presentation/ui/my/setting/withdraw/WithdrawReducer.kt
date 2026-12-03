package com.picke.presentation.ui.my.setting.withdraw

import com.picke.presentation.ui.my.setting.withdraw.model.WithdrawMutation
import com.picke.presentation.ui.my.setting.withdraw.model.WithdrawUiAction
import com.picke.presentation.ui.my.setting.withdraw.model.WithdrawUiState

internal fun reduce(state: WithdrawUiState, action: WithdrawUiAction): WithdrawUiState =
    when (action) {
        is WithdrawUiAction.SideEffectOnly -> state

        is WithdrawUiAction.ReasonSelect -> state.copy(selectedReason = action.reason)

        WithdrawUiAction.SubmitClick -> {
            if (state.selectedReason != null) state.copy(isConfirmDialogVisible = true) else state
        }

        WithdrawUiAction.WithdrawConfirm -> {
            if (state.isWithdrawEnabled) {
                state.copy(isConfirmDialogVisible = false, isRequesting = true)
            } else {
                state
            }
        }

        WithdrawUiAction.WithdrawDismiss -> state.copy(isConfirmDialogVisible = false)
    }

internal fun reduce(state: WithdrawUiState, mutation: WithdrawMutation): WithdrawUiState {
    val reduced = when (mutation) {
        WithdrawMutation.RequestFailed -> state

        is WithdrawMutation.NicknameLoaded -> {
            state.copy(isLoading = false, nickname = mutation.nickname)
        }

        WithdrawMutation.NicknameLoadFailed -> state.copy(isLoading = false)
    }
    return if (mutation is WithdrawMutation.RequestFinished) reduced.copy(isRequesting = false) else reduced
}