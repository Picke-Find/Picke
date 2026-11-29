package com.picke.presentation.ui.vote.model

data class VoteUiState(
    val voteType: VoteType,
    val isLoading: Boolean = true,
    val isRequesting: Boolean = false,
    val battleDetail: BattleDetailUiModel? = null,
    val selectedOptionId: Long? = null,
    val isPointShortageDialogVisible: Boolean = false
) {
    val isSubmitEnabled: Boolean
        get() = selectedOptionId != null && !isRequesting
}