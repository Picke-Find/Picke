package com.picke.presentation.notification

import com.picke.presentation.navigation.AppRoute
import com.picke.presentation.ui.my.noticeevent.model.NoticeEventTab

private const val KEY_TYPE = "type"
private const val KEY_BATTLE_ID = "battleId"
private const val KEY_PERSPECTIVE_ID = "perspectiveId"
private const val KEY_COMMENT_ID = "commentId"
private const val TYPE_BATTLE = "BATTLE"
private const val TYPE_COMMENT = "COMMENT"
private const val TYPE_NOTICE = "NOTICE"
private const val TYPE_EVENT = "EVENT"

internal fun pushRoute(data: Map<String, String>): AppRoute? {
    return when (data[KEY_TYPE]) {
        TYPE_BATTLE -> {
            val battleId = data[KEY_BATTLE_ID]?.toLongOrNull() ?: return null
            AppRoute.BattleRouting(battleId)
        }

        TYPE_COMMENT -> {
            val perspectiveId = data[KEY_PERSPECTIVE_ID]?.toLongOrNull() ?: return null
            val commentId = data[KEY_COMMENT_ID]?.toLongOrNull()
            AppRoute.Comment(perspectiveId = perspectiveId, commentId = commentId)
        }

        TYPE_NOTICE -> AppRoute.NoticeEvent(NoticeEventTab.NOTICE.apiValue)

        TYPE_EVENT -> AppRoute.NoticeEvent(NoticeEventTab.EVENT.apiValue)

        else -> null
    }
}