package com.picke.presentation.ui.comment.model

sealed interface CommentUiAction {

    sealed interface StateOnly : CommentUiAction

    sealed interface SideEffectOnly : CommentUiAction

    data object BackClick : SideEffectOnly

    data object Refresh : CommentUiAction

    data class PerspectiveLikeClick(
        val isLiked: Boolean,
        val isMine: Boolean
    ) : CommentUiAction

    data class PerspectiveEditClick(val content: String) : CommentUiAction

    data object PerspectiveDeleteClick : StateOnly

    data object PerspectiveReportClick : StateOnly

    data class CommentLikeClick(
        val commentId: Long,
        val isLiked: Boolean,
        val isMine: Boolean
    ) : CommentUiAction

    data class CommentEditClick(
        val commentId: Long,
        val content: String
    ) : CommentUiAction

    data class CommentDeleteClick(val commentId: Long) : StateOnly

    data class CommentReportClick(val commentId: Long) : StateOnly

    data class SubmitClick(val content: String) : CommentUiAction

    data object DeleteConfirm : CommentUiAction

    data object ReportConfirm : CommentUiAction

    data object DialogDismiss : StateOnly

    data object ScrollTargetConsume : StateOnly
}