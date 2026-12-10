package com.picke.presentation.ui.classroom.classvote.model

data class ClassVoteUiState(
    val isLoading: Boolean = true,
    val isRequesting: Boolean = false,
    val classVote: ClassVoteUiModel? = null,
    val selectedOptionId: Long? = null
) {
    val isSubmitEnabled: Boolean
        get() = selectedOptionId != null && !isRequesting
}