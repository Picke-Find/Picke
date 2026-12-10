package com.picke.presentation.ui.comment.model

sealed interface CommentUiEvent {

    data object NavigateBack : CommentUiEvent

    data object ShowLoadFailedToast : CommentUiEvent

    data object ShowActionFailedToast : CommentUiEvent

    data object ShowOwnPerspectiveLikeToast : CommentUiEvent

    data object ShowOwnCommentLikeToast : CommentUiEvent

    data object ShowPerspectiveRequiredToast : CommentUiEvent

    data object ShowReportedToast : CommentUiEvent

    data object ShowAlreadyReportedToast : CommentUiEvent

    data object HideKeyboard : CommentUiEvent
}