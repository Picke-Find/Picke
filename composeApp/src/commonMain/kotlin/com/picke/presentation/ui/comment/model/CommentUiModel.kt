package com.picke.presentation.ui.comment.model

import com.picke.domain.feature.comment.model.CommentBoard

data class CommentUiModel(
    val commentId: Long,
    val profileImageUrl: String?,
    val nickname: String,
    val stance: String?,
    val content: String,
    val createdAt: String,
    val likeCount: Int,
    val isLiked: Boolean,
    val isMine: Boolean
)

fun CommentBoard.toUiModel(): CommentUiModel = CommentUiModel(
    commentId = commentId,
    profileImageUrl = user.characterImageUrl,
    nickname = user.nickname,
    stance = stance,
    content = content,
    createdAt = createdAt,
    likeCount = likeCount,
    isLiked = isLiked,
    isMine = isMine
)