package com.picke.presentation.ui.comment

import com.picke.presentation.ui.comment.model.CommentMutation
import com.picke.presentation.ui.comment.model.CommentUiAction
import com.picke.presentation.ui.comment.model.CommentUiState

internal fun reduce(state: CommentUiState, action: CommentUiAction): CommentUiState =
    when (action) {
        is CommentUiAction.SideEffectOnly -> state

        CommentUiAction.Refresh -> if (state.isRefreshEnabled) state.copy(isRefreshing = true) else state
    }

internal fun reduce(state: CommentUiState, mutation: CommentMutation): CommentUiState =
    when (mutation) {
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
    }