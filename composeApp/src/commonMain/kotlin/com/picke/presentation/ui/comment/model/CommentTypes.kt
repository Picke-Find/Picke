package com.picke.presentation.ui.comment.model

sealed interface CommentDialog {

    data class CommentDelete(val commentId: Long) : CommentDialog

    data class CommentReport(val commentId: Long) : CommentDialog
}