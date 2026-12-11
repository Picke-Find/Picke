package com.picke.presentation.ui.classroom.classmyopinion.model

import com.picke.domain.feature.classroom.model.ClassResultMyActivityCommentBoard

data class ClassMyCommentUiModel(
    val commentId: Long,
    val perspectiveTitle: String,
    val content: String
)

fun ClassResultMyActivityCommentBoard.toUiModel(): ClassMyCommentUiModel = ClassMyCommentUiModel(
    commentId = commentId,
    perspectiveTitle = perspectiveTitle,
    content = content
)