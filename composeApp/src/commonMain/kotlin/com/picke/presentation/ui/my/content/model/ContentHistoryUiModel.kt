package com.picke.presentation.ui.my.content.model

import com.picke.domain.feature.mypage.model.MyContentActivityItem

data class ContentHistoryUiModel(
    val perspectiveId: Long,
    val profileImageUrl: String?,
    val nickname: String,
    val optionTitle: String?,
    val content: String,
    val likeCount: Int,
    val createdAt: String
)

fun MyContentActivityItem.toUiModel(): ContentHistoryUiModel =
    ContentHistoryUiModel(
        perspectiveId = perspectiveId,
        profileImageUrl = author.characterImageUrl,
        nickname = author.nickname,
        optionTitle = optionTitle,
        content = content,
        likeCount = likeCount,
        createdAt = createdAt
    )