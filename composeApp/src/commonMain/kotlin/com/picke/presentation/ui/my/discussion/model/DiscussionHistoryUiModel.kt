package com.picke.presentation.ui.my.discussion.model

import com.picke.domain.feature.mypage.model.MyBattleRecordItem
import com.picke.presentation.util.formatDate

data class DiscussionHistoryUiModel(
    val battleId: Long,
    val category: String?,
    val title: String,
    val summary: String?,
    val dateText: String
)

fun MyBattleRecordItem.toUiModel(): DiscussionHistoryUiModel =
    DiscussionHistoryUiModel(
        battleId = battleId,
        category = category,
        title = title,
        summary = summary,
        dateText = formatDate(createdAt)
    )