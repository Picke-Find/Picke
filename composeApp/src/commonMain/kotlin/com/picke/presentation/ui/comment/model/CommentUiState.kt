package com.picke.presentation.ui.comment.model

import com.picke.presentation.ui.perspective.model.PerspectiveUiModel

data class CommentUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isRequesting: Boolean = false,
    val perspective: PerspectiveUiModel? = null,
    val editTarget: CommentEditTarget? = null,
    val dialog: CommentDialog? = null
) {
    val editingId: Long?
        get() = when (editTarget) {
            CommentEditTarget.Perspective -> perspective?.perspectiveId

            is CommentEditTarget.Comment -> editTarget.commentId

            null -> null
        }

    val isReportDialogVisible: Boolean
        get() = dialog == CommentDialog.PerspectiveReport || dialog is CommentDialog.CommentReport

    internal val isRefreshEnabled: Boolean
        get() = !isLoading && !isRefreshing

    internal val isLikeEnabled: Boolean
        get() = !isRequesting

    internal val isDeleteEnabled: Boolean
        get() = dialog is CommentDialog.CommentDelete && !isRequesting

    internal val isReportEnabled: Boolean
        get() = isReportDialogVisible && !isRequesting

    internal fun isSubmitEnabled(content: String): Boolean =
        content.isNotBlank() && !isLoading && !isRequesting
}