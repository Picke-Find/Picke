package com.picke.presentation.ui.comment

import com.picke.presentation.ui.comment.model.CommentMutation
import com.picke.presentation.ui.comment.model.CommentUiAction
import com.picke.presentation.ui.comment.model.CommentUiState

internal fun reduce(state: CommentUiState, action: CommentUiAction): CommentUiState =
    when (action) {
        is CommentUiAction.SideEffectOnly -> state

        CommentUiAction.Refresh -> if (state.isRefreshEnabled) state.copy(isRefreshing = true) else state

        is CommentUiAction.EditClick -> state.copy(editingCommentId = action.commentId)

        is CommentUiAction.SubmitClick -> {
            if (state.isSubmitEnabled(action.content)) state.copy(isRequesting = true) else state
        }
    }

internal fun reduce(state: CommentUiState, mutation: CommentMutation): CommentUiState {
    val reduced = when (mutation) {
        CommentMutation.RequestFailed -> state

        is CommentMutation.PerspectiveLoaded -> {
            state.copy(
                isLoading = false,
                isRefreshing = false,
                perspective = mutation.perspective
            )
        }

        CommentMutation.PerspectiveLoadFailed -> {
            state.copy(
                isLoading = false,
                isRefreshing = false
            )
        }

        CommentMutation.CommentSubmitted -> state.copy(editingCommentId = null)
    }
    return if (mutation is CommentMutation.RequestFinished) reduced.copy(isRequesting = false) else reduced
}