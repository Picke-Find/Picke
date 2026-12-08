package com.picke.presentation.ui.alarm.model

import com.picke.domain.feature.alarm.model.AlarmItemBoard

data class AlarmUiModel(
    val notificationId: Long,
    val category: AlarmCategory,
    val detailCode: AlarmDetailCode,
    val title: String,
    val body: String?,
    val target: AlarmTarget,
    val isRead: Boolean,
    val createdAt: String
)

fun AlarmItemBoard.toUiModel(): AlarmUiModel {
    val alarmDetailCode = AlarmDetailCode.from(detailCode)

    return AlarmUiModel(
        notificationId = notificationId,
        category = AlarmCategory.from(category),
        detailCode = alarmDetailCode,
        title = title,
        body = body,
        target = target(alarmDetailCode),
        isRead = isRead,
        createdAt = createdAt
    )
}

private fun AlarmItemBoard.target(code: AlarmDetailCode): AlarmTarget = when (code) {
    AlarmDetailCode.NEW_BATTLE -> referenceId?.let { AlarmTarget.Battle(it) } ?: AlarmTarget.None

    AlarmDetailCode.COMMENT_LIKE,
    AlarmDetailCode.NEW_COMMENT -> {
        perspectiveId?.let { AlarmTarget.Comment(it, referenceId) } ?: AlarmTarget.None
    }

    AlarmDetailCode.DAILY_MESSAGE -> AlarmTarget.TodayBattle

    AlarmDetailCode.CREDIT_EARNED -> AlarmTarget.Point

    AlarmDetailCode.POLICY_CHANGE,
    AlarmDetailCode.PROMOTION -> AlarmTarget.NoticeEventDetail

    AlarmDetailCode.VOTE_RESULT,
    AlarmDetailCode.UNKNOWN -> AlarmTarget.None
}