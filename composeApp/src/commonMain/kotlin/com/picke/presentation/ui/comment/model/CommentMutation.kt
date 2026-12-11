package com.picke.presentation.ui.comment.model

import com.picke.presentation.ui.perspective.model.PerspectiveUiModel

internal sealed interface CommentMutation {

    sealed interface RequestFinished : CommentMutation

    data object RequestFailed : RequestFinished

    data class PerspectiveLoaded(
        val perspective: PerspectiveUiModel,
        val isClassClosed: Boolean
    ) : CommentMutation

    data object PerspectiveLoadFailed : CommentMutation

    data class PerspectiveLikeToggled(
        val likeCount: Int,
        val isLiked: Boolean
    ) : RequestFinished

    data object PerspectiveReported : RequestFinished

    data object CommentLikeToggled : RequestFinished

    data class PerspectiveUpdated(val content: String) : RequestFinished

    data object CommentUpdated : RequestFinished

    data object CommentCreated : RequestFinished

    data class CommentDeleted(val commentId: Long) : RequestFinished

    data object CommentReported : RequestFinished

    data class ScrollTargetSearched(
        val isFound: Boolean,
        val isLastPage: Boolean
    ) : CommentMutation
}