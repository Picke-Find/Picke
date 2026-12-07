package com.picke.presentation.ui.alarm.model

import com.picke.domain.feature.alarm.model.AlarmItemBoard

data class AlarmUiModel(
    val notificationId: Long,
    val category: AlarmCategory,
    val detailCode: AlarmDetailCode,
    val title: String,
    val body: String?,
    val isRead: Boolean,
    val createdAt: String
)

fun AlarmItemBoard.toUiModel(): AlarmUiModel =
    AlarmUiModel(
        notificationId = notificationId,
        category = AlarmCategory.from(category),
        detailCode = AlarmDetailCode.from(detailCode),
        title = title,
        body = body,
        isRead = isRead,
        createdAt = createdAt
    )