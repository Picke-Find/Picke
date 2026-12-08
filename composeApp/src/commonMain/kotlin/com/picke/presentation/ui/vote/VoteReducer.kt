package com.picke.presentation.ui.vote

import com.picke.presentation.ui.component.dialog.ShareChannel
import com.picke.presentation.ui.vote.model.VoteMutation
import com.picke.presentation.ui.vote.model.VoteUiAction
import com.picke.presentation.ui.vote.model.VoteUiState

internal fun reduce(state: VoteUiState, action: VoteUiAction): VoteUiState = when (action) {
    is VoteUiAction.SideEffectOnly -> state

    VoteUiAction.ShareClick -> {
        state.copy(
            isRequesting = state.isRequesting || state.isShareLinkFetchNeeded,
            share = state.share.copy(isDialogVisible = true)
        )
    }

    is VoteUiAction.OptionSelect -> state.copy(selectedOptionId = action.optionId)

    VoteUiAction.SubmitClick -> if (state.isSubmitEnabled) state.copy(isRequesting = true) else state

    is VoteUiAction.ShareChannelClick -> {
        state.copy(
            share = state.share.copy(isDialogVisible = false),
            isInstagramCaptureRequested = action.channel == ShareChannel.INSTAGRAM
        )
    }

    VoteUiAction.ShareDismiss -> state.copy(share = state.share.copy(isDialogVisible = false))

    VoteUiAction.PointShortageConfirm -> state.copy(isPointShortageDialogVisible = false)

    VoteUiAction.PointShortageDismiss -> state.copy(isPointShortageDialogVisible = false)

    is VoteUiAction.InstagramCaptureReceive -> state.copy(isInstagramCaptureRequested = false)
}

internal fun reduce(state: VoteUiState, mutation: VoteMutation): VoteUiState {
    val reduced = when (mutation) {
        VoteMutation.RequestFailed -> state

        is VoteMutation.BattleDetailLoaded -> {
            state.copy(
                isLoading = false,
                battleDetail = mutation.battleDetail
            )
        }

        VoteMutation.BattleDetailLoadFailed -> state.copy(isLoading = false, battleDetail = null)

        is VoteMutation.ShareLinkLoaded -> {
            val share = state.share.copy(
                shareUrl = mutation.shareUrl,
                kakaoShareContent = mutation.kakaoShareContent
            )
            state.copy(share = share)
        }

        VoteMutation.PointShortage -> state.copy(isPointShortageDialogVisible = true)
    }
    return if (mutation is VoteMutation.RequestFinished) reduced.copy(isRequesting = false) else reduced
}