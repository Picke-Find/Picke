package com.picke.presentation.ui.my.point

import com.picke.presentation.ui.my.point.model.PointMutation
import com.picke.presentation.ui.my.point.model.PointUiAction
import com.picke.presentation.ui.my.point.model.PointUiState

internal fun reduce(state: PointUiState, action: PointUiAction): PointUiState = when (action) {
    is PointUiAction.SideEffectOnly -> state

    PointUiAction.ProposalClick -> state.copy(isProposalDialogVisible = true)

    PointUiAction.Refresh -> if (state.isRefreshEnabled) state.copy(isRefreshing = true) else state

    PointUiAction.ProposalConfirm -> state.copy(isProposalDialogVisible = false)

    PointUiAction.ProposalDismiss -> state.copy(isProposalDialogVisible = false)
}

internal fun reduce(state: PointUiState, mutation: PointMutation): PointUiState = when (mutation) {
    PointMutation.HistoriesLoaded -> state.copy(isRefreshing = false)
}