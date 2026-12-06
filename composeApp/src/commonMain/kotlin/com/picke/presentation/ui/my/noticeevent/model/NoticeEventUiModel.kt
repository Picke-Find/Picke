package com.picke.presentation.ui.my.noticeevent.model

import com.picke.domain.feature.alarm.model.AlarmItemBoard

data class NoticeEventUiModel(
    val notificationId: Long,
    val type: NoticeEventTab,
    val title: String,
    val createdAt: String
)

fun AlarmItemBoard.toUiModel(): NoticeEventUiModel =
    NoticeEventUiModel(
        notificationId = notificationId,
        type = NoticeEventTab.from(category),
        title = title,
        createdAt = createdAt
    )