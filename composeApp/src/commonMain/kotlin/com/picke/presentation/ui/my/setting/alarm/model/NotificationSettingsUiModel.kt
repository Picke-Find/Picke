package com.picke.presentation.ui.my.setting.alarm.model

import com.picke.domain.feature.mypage.model.NotificationSettingsBoard

data class NotificationSettingsUiModel(
    val newBattleEnabled: Boolean,
    val battleResultEnabled: Boolean,
    val commentReplyEnabled: Boolean,
    val newCommentEnabled: Boolean,
    val contentLikeEnabled: Boolean,
    val marketingEventEnabled: Boolean
) {
    fun isEnabled(setting: NotificationSetting): Boolean = when (setting) {
        NotificationSetting.NEW_BATTLE -> newBattleEnabled

        NotificationSetting.BATTLE_RESULT -> battleResultEnabled

        NotificationSetting.COMMENT_REPLY -> commentReplyEnabled

        NotificationSetting.NEW_COMMENT -> newCommentEnabled

        NotificationSetting.CONTENT_LIKE -> contentLikeEnabled

        NotificationSetting.MARKETING_EVENT -> marketingEventEnabled
    }
}

fun NotificationSettingsBoard.toUiModel(): NotificationSettingsUiModel =
    NotificationSettingsUiModel(
        newBattleEnabled = newBattleEnabled,
        battleResultEnabled = battleResultEnabled,
        commentReplyEnabled = commentReplyEnabled,
        newCommentEnabled = newCommentEnabled,
        contentLikeEnabled = contentLikeEnabled,
        marketingEventEnabled = marketingEventEnabled
    )