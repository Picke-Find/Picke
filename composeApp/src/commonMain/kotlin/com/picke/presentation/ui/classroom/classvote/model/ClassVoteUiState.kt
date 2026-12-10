package com.picke.presentation.ui.classroom.classvote.model

import com.picke.presentation.ui.vote.model.VoteType

data class ClassVoteUiState(
    val voteType: VoteType,
    val isLoading: Boolean = true,
    val isRequesting: Boolean = false,
    val classVote: ClassVoteUiModel? = null,
    val selectedOptionId: Long? = null
) {
    val isSubmitEnabled: Boolean
        get() = selectedOptionId != null && !isRequesting
}