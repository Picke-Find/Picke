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

    fun withEnabled(setting: NotificationSetting, isEnabled: Boolean): NotificationSettingsUiModel =
        when (setting) {
            NotificationSetting.NEW_BATTLE -> copy(newBattleEnabled = isEnabled)

            NotificationSetting.BATTLE_RESULT -> copy(battleResultEnabled = isEnabled)

            NotificationSetting.COMMENT_REPLY -> copy(commentReplyEnabled = isEnabled)

            NotificationSetting.NEW_COMMENT -> copy(newCommentEnabled = isEnabled)

            NotificationSetting.CONTENT_LIKE -> copy(contentLikeEnabled = isEnabled)

            NotificationSetting.MARKETING_EVENT -> copy(marketingEventEnabled = isEnabled)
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

fun NotificationSettingsUiModel.toBoard(): NotificationSettingsBoard =
    NotificationSettingsBoard(
        newBattleEnabled = newBattleEnabled,
        battleResultEnabled = battleResultEnabled,
        commentReplyEnabled = commentReplyEnabled,
        newCommentEnabled = newCommentEnabled,
        contentLikeEnabled = contentLikeEnabled,
        marketingEventEnabled = marketingEventEnabled
    )