package com.picke.presentation.ui.perspective.model

import com.picke.domain.feature.perspective.model.MyPerspectiveBoard
import com.picke.domain.feature.perspective.model.PerspectiveBoard
import com.picke.domain.feature.perspective.model.PerspectiveDetailBoard

data class PerspectiveUiModel(
    val perspectiveId: Long,
    val profileImageUrl: String?,
    val nickname: String,
    val optionTitle: String,
    val content: String,
    val createdAt: String,
    val likeCount: Int,
    val commentCount: Int,
    val isLiked: Boolean,
    val isMine: Boolean,
    val status: PerspectiveStatus = PerspectiveStatus.PUBLISHED
)

fun PerspectiveBoard.toUiModel(): PerspectiveUiModel = PerspectiveUiModel(
    perspectiveId = perspectiveId,
    profileImageUrl = characterImageUrl,
    nickname = nickname,
    optionTitle = optionTitle,
    content = content,
    createdAt = createdAt,
    likeCount = likeCount,
    commentCount = commentCount,
    isLiked = isLiked,
    isMine = isMyPerspective
)

fun MyPerspectiveBoard.toUiModel(): PerspectiveUiModel = PerspectiveUiModel(
    perspectiveId = perspectiveId,
    profileImageUrl = characterImageUrl,
    nickname = nickname,
    optionTitle = optionTitle,
    content = content,
    createdAt = createdAt,
    likeCount = likeCount,
    commentCount = commentCount,
    isLiked = isLiked,
    isMine = true,
    status = PerspectiveStatus.from(status)
)

fun PerspectiveDetailBoard.toUiModel(): PerspectiveUiModel = PerspectiveUiModel(
    perspectiveId = perspectiveId,
    profileImageUrl = characterImageUrl,
    nickname = nickname,
    optionTitle = optionTitle,
    content = content,
    createdAt = createdAt,
    likeCount = likeCount,
    commentCount = commentCount,
    isLiked = isLiked,
    isMine = isMyPerspective
)