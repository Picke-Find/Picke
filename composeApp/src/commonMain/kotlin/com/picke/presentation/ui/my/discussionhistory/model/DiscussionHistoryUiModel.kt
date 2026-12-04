package com.picke.presentation.ui.my.discussionhistory.model

import com.picke.domain.feature.mypage.model.DiscussionHistoryItem
import com.picke.presentation.util.formatDate

data class DiscussionHistoryUiModel(
    val battleId: Long,
    val category: String?,
    val title: String,
    val summary: String?,
    val dateText: String
)

fun DiscussionHistoryItem.toUiModel(): DiscussionHistoryUiModel =
    DiscussionHistoryUiModel(
        battleId = battleId,
        category = category,
        title = title,
        summary = summary,
        dateText = formatDate(createdAt)
    )