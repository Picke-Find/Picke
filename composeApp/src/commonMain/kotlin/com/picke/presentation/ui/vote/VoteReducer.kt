package com.picke.presentation.ui.vote

import com.picke.presentation.ui.vote.model.VoteMutation
import com.picke.presentation.ui.vote.model.VoteUiAction
import com.picke.presentation.ui.vote.model.VoteUiState

internal fun reduce(state: VoteUiState, action: VoteUiAction): VoteUiState = when (action) {
    is VoteUiAction.SideEffectOnly -> state

    is VoteUiAction.OptionSelect -> state.copy(selectedOptionId = action.optionId)
}

internal fun reduce(state: VoteUiState, mutation: VoteMutation): VoteUiState = when (mutation) {
    is VoteMutation.BattleDetailLoaded -> state.copy(
        isLoading = false,
        battleDetail = mutation.battleDetail
    )

    VoteMutation.BattleDetailLoadFailed -> state.copy(isLoading = false, battleDetail = null)
}