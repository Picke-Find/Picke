package com.picke.presentation.ui.comment.model

sealed interface CommentUiEvent {

    data object NavigateBack : CommentUiEvent

    data object ShowLoadFailedToast : CommentUiEvent

    data object ShowActionFailedToast : CommentUiEvent

    data object ShowOwnCommentLikeToast : CommentUiEvent

    data object HideKeyboard : CommentUiEvent
}