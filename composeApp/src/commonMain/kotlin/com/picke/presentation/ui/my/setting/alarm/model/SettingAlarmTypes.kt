package com.picke.presentation.ui.my.setting.alarm.model

enum class NotificationSettingCategory {
    FUNCTION,
    SOCIAL,
    MARKETING
}

enum class NotificationSetting(val category: NotificationSettingCategory) {
    NEW_BATTLE(NotificationSettingCategory.FUNCTION),
    BATTLE_RESULT(NotificationSettingCategory.FUNCTION),
    COMMENT_REPLY(NotificationSettingCategory.SOCIAL),
    NEW_COMMENT(NotificationSettingCategory.SOCIAL),
    CONTENT_LIKE(NotificationSettingCategory.SOCIAL),
    MARKETING_EVENT(NotificationSettingCategory.MARKETING);

    companion object {
        fun of(category: NotificationSettingCategory): List<NotificationSetting> =
            entries.filter { it.category == category }
    }
}