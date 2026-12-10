package com.picke.presentation.ui.classroom.classvote.model

data class ClassVoteUiState(
    val classVoteType: ClassVoteType,
    val isLoading: Boolean = true,
    val isRequesting: Boolean = false,
    val classVote: ClassVoteUiModel? = null,
    val selectedOptionId: Long? = null
) {
    internal val isSubmitEnabled: Boolean
        get() = selectedOptionId != null && !isRequesting
}