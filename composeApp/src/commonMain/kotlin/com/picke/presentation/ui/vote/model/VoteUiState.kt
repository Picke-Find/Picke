package com.picke.presentation.ui.vote.model

data class VoteUiState(
    val voteType: VoteType,
    val isLoading: Boolean = true,
    val battleDetail: BattleDetailUiModel? = null,
    val selectedOptionId: Long? = null
)