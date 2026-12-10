package com.picke.presentation.ui.classroom.classvote

import com.picke.presentation.ui.classroom.classvote.model.ClassVoteMutation
import com.picke.presentation.ui.classroom.classvote.model.ClassVoteUiAction
import com.picke.presentation.ui.classroom.classvote.model.ClassVoteUiState

internal fun reduce(state: ClassVoteUiState, action: ClassVoteUiAction): ClassVoteUiState =
    when (action) {
        is ClassVoteUiAction.SideEffectOnly -> state

        is ClassVoteUiAction.OptionSelect -> state.copy(selectedOptionId = action.optionId)

        ClassVoteUiAction.SubmitClick -> if (state.isSubmitEnabled) state.copy(isRequesting = true) else state
    }

internal fun reduce(state: ClassVoteUiState, mutation: ClassVoteMutation): ClassVoteUiState {
    val reduced = when (mutation) {
        ClassVoteMutation.RequestFailed -> state

        is ClassVoteMutation.ClassVoteLoaded -> state.copy(isLoading = false, classVote = mutation.classVote)

        ClassVoteMutation.ClassVoteLoadFailed -> state.copy(isLoading = false, classVote = null)
    }
    return if (mutation is ClassVoteMutation.RequestFinished) reduced.copy(isRequesting = false) else reduced
}