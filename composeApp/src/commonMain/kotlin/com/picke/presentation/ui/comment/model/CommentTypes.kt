package com.picke.presentation.ui.comment.model

sealed interface CommentEditTarget {

    data object Perspective : CommentEditTarget

    data class Comment(val commentId: Long) : CommentEditTarget
}

sealed interface CommentDialog {

    data object PerspectiveDelete : CommentDialog

    data object PerspectiveReport : CommentDialog

    data class CommentDelete(val commentId: Long) : CommentDialog

    data class CommentReport(val commentId: Long) : CommentDialog
}