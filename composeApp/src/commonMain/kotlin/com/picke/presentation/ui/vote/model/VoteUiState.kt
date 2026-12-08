package com.picke.presentation.ui.vote.model

import com.picke.presentation.share.ShareUiState

data class VoteUiState(
    val voteType: VoteType,
    val isLoading: Boolean = true,
    val isRequesting: Boolean = false,
    val battleDetail: BattleDetailUiModel? = null,
    val selectedOptionId: Long? = null,
    val share: ShareUiState = ShareUiState(),
    val isInstagramCaptureRequested: Boolean = false,
    val isPointShortageDialogVisible: Boolean = false
) {
    val isSubmitEnabled: Boolean
        get() = selectedOptionId != null && !isRequesting

    internal val isShareLinkFetchNeeded: Boolean
        get() = share.shareUrl == null && !isRequesting
}