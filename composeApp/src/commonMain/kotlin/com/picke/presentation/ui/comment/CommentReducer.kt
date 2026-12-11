package com.picke.presentation.ui.comment

import com.picke.presentation.ui.comment.model.CommentDialog
import com.picke.presentation.ui.comment.model.CommentEditTarget
import com.picke.presentation.ui.comment.model.CommentMutation
import com.picke.presentation.ui.comment.model.CommentUiAction
import com.picke.presentation.ui.comment.model.CommentUiState

private const val MAX_SCROLL_TARGET_SEARCH_PAGES = 5

internal fun reduce(state: CommentUiState, action: CommentUiAction): CommentUiState =
    when (action) {
        is CommentUiAction.SideEffectOnly -> state

        CommentUiAction.Refresh -> if (state.isRefreshEnabled) state.copy(isRefreshing = true) else state

        is CommentUiAction.PerspectiveLikeClick -> {
            if (!action.isMine && state.isLikeEnabled) state.copy(isRequesting = true) else state
        }

        is CommentUiAction.PerspectiveEditClick -> state.copy(editTarget = CommentEditTarget.Perspective)

        CommentUiAction.PerspectiveDeleteClick -> state.copy(dialog = CommentDialog.PerspectiveDelete)

        CommentUiAction.PerspectiveReportClick -> state.copy(dialog = CommentDialog.PerspectiveReport)

        is CommentUiAction.CommentLikeClick -> {
            if (!action.isMine && state.isLikeEnabled) state.copy(isRequesting = true) else state
        }

        is CommentUiAction.CommentEditClick -> {
            state.copy(editTarget = CommentEditTarget.Comment(action.commentId))
        }

        is CommentUiAction.CommentDeleteClick -> {
            state.copy(dialog = CommentDialog.CommentDelete(action.commentId))
        }

        is CommentUiAction.CommentReportClick -> {
            state.copy(dialog = CommentDialog.CommentReport(action.commentId))
        }

        is CommentUiAction.SubmitClick -> {
            if (state.isSubmitEnabled(action.content)) state.copy(isRequesting = true) else state
        }

        CommentUiAction.DeleteConfirm -> {
            state.copy(isRequesting = state.isRequesting || state.isDeleteEnabled, dialog = null)
        }

        CommentUiAction.ReportConfirm -> {
            state.copy(isRequesting = state.isRequesting || state.isReportEnabled, dialog = null)
        }

        CommentUiAction.DialogDismiss -> state.copy(dialog = null)

        CommentUiAction.ScrollTargetConsume -> state.copy(scrollTargetCommentId = null)
    }

internal fun reduce(state: CommentUiState, mutation: CommentMutation): CommentUiState {
    val reduced = when (mutation) {
        CommentMutation.RequestFailed -> state

        is CommentMutation.PerspectiveLoaded -> {
            state.copy(
                isLoading = false,
                isRefreshing = false,
                perspective = mutation.perspective,
                isClassClosed = mutation.isClassClosed
            )
        }

        CommentMutation.PerspectiveLoadFailed -> {
            state.copy(
                isLoading = false,
                isRefreshing = false
            )
        }

        is CommentMutation.PerspectiveLikeToggled -> {
            val perspective = state.perspective?.copy(
                likeCount = mutation.likeCount,
                isLiked = mutation.isLiked
            )
            state.copy(perspective = perspective)
        }

        CommentMutation.PerspectiveReported -> state

        CommentMutation.CommentLikeToggled -> state

        is CommentMutation.PerspectiveUpdated -> {
            state.copy(
                perspective = state.perspective?.copy(content = mutation.content),
                editTarget = null
            )
        }

        CommentMutation.CommentUpdated -> state.copy(editTarget = null)

        CommentMutation.CommentCreated -> {
            val perspective = state.perspective?.let { current ->
                val commentCount = current.commentCount + 1
                current.copy(commentCount = commentCount)
            }
            state.copy(
                perspective = perspective,
                editTarget = null
            )
        }

        is CommentMutation.CommentDeleted -> {
            val deletedTarget = CommentEditTarget.Comment(mutation.commentId)
            val perspective = state.perspective?.let { current ->
                val commentCount = (current.commentCount - 1).coerceAtLeast(0)
                current.copy(commentCount = commentCount)
            }
            state.copy(
                perspective = perspective,
                editTarget = state.editTarget?.takeIf { it != deletedTarget }
            )
        }

        CommentMutation.CommentReported -> state

        is CommentMutation.ScrollTargetSearched -> {
            val searchedPageCount = state.scrollTargetSearchedPageCount + 1
            val isSearchFinished =
                mutation.isLastPage || searchedPageCount >= MAX_SCROLL_TARGET_SEARCH_PAGES
            when {
                mutation.isFound -> state
                isSearchFinished -> state.copy(scrollTargetCommentId = null)
                else -> state.copy(scrollTargetSearchedPageCount = searchedPageCount)
            }
        }
    }
    return if (mutation is CommentMutation.RequestFinished) reduced.copy(isRequesting = false) else reduced
}