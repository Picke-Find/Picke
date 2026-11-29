package com.picke.presentation.ui.vote

import com.picke.presentation.ui.vote.model.VoteMutation
import com.picke.presentation.ui.vote.model.VoteUiAction
import com.picke.presentation.ui.vote.model.VoteUiState

internal fun reduce(state: VoteUiState, action: VoteUiAction): VoteUiState = when (action) {
    is VoteUiAction.SideEffectOnly -> state

    is VoteUiAction.OptionSelect -> state.copy(selectedOptionId = action.optionId)

    VoteUiAction.SubmitClick -> if (state.isSubmitEnabled) state.copy(isRequesting = true) else state

    VoteUiAction.PointShortageConfirm -> state.copy(isPointShortageDialogVisible = false)

    VoteUiAction.PointShortageDismiss -> state.copy(isPointShortageDialogVisible = false)
}

internal fun reduce(state: VoteUiState, mutation: VoteMutation): VoteUiState {
    val reduced = when (mutation) {
        VoteMutation.RequestFailed -> state

        is VoteMutation.BattleDetailLoaded -> state.copy(
            isLoading = false,
            battleDetail = mutation.battleDetail
        )

        VoteMutation.BattleDetailLoadFailed -> state.copy(isLoading = false, battleDetail = null)

        VoteMutation.PointShortage -> state.copy(isPointShortageDialogVisible = true)
    }
    return if (mutation is VoteMutation.RequestFinished) reduced.copy(isRequesting = false) else reduced
}