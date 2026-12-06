package com.picke.presentation.ui.my.noticeevent.noticeeventdetail.model

import com.picke.domain.feature.alarm.model.AlarmDetailBoard

data class NoticeEventDetailUiModel(
    val title: String,
    val body: String,
    val createdAt: String
)

fun AlarmDetailBoard.toUiModel(): NoticeEventDetailUiModel =
    NoticeEventDetailUiModel(
        title = title,
        body = body,
        createdAt = createdAt
    )