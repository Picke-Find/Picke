package com.picke.presentation.ui.comment.model

sealed interface CommentUiAction {

    sealed interface SideEffectOnly : CommentUiAction

    data object BackClick : SideEffectOnly

    data object Refresh : CommentUiAction
}