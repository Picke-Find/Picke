package com.picke.presentation.navigation

sealed class AppRoute(val route: String) {

    object Login : AppRoute("login_screen")

    object Alarm : AppRoute("alarm_screen")

    object Setting : AppRoute("setting_screen")

    object SettingAlarm : AppRoute("setting_alarm_screen")

    object Withdraw : AppRoute("withdraw_screen")

    object Point : AppRoute("point_screen")

    object BattleProposal : AppRoute("battle_proposal_screen")

    object PhilosopherType : AppRoute("philosopher_type_screen")

    object SharedPhilosopherType : AppRoute("shared_philosopher_type_screen/{$ARG_SHARE_KEY}") {
        fun createRoute(shareKey: String): String = "shared_philosopher_type_screen/$shareKey"
    }

    object DiscussionHistory : AppRoute("discussion_history_screen")

    object ContentHistory : AppRoute("content_history_screen")

    object Ticket : AppRoute("ticket_screen")

    object TicketRegister : AppRoute("ticket_register_screen")

    object TicketRegisterComplete : AppRoute("ticket_register_complete_screen")

    object NoticeEvent : AppRoute("notice_event_screen?$ARG_NOTICE_EVENT_TAB={$ARG_NOTICE_EVENT_TAB}") {
        fun createRoute(tab: String? = null): String =
            if (tab == null) "notice_event_screen" else "notice_event_screen?$ARG_NOTICE_EVENT_TAB=$tab"
    }

    object NoticeEventDetail :
        AppRoute("notice_event_detail_screen/{$ARG_NOTICE_EVENT_TAB}/{$ARG_NOTIFICATION_ID}") {
        fun createRoute(tab: String, notificationId: Long): String =
            "notice_event_detail_screen/$tab/$notificationId"
    }

    object BattleRouting : AppRoute("battle_routing_screen/{$ARG_BATTLE_ID}") {
        fun createRoute(battleId: Long): String = "battle_routing_screen/$battleId"
    }

    object PreVote : AppRoute("pre_vote_screen/{$ARG_BATTLE_ID}") {
        fun createRoute(battleId: Long): String = "pre_vote_screen/$battleId"
    }

    object Scenario : AppRoute("scenario_screen/{$ARG_BATTLE_ID}") {
        fun createRoute(battleId: Long): String = "scenario_screen/$battleId"
    }

    object PostVote : AppRoute("post_vote_screen/{$ARG_BATTLE_ID}") {
        fun createRoute(battleId: Long): String = "post_vote_screen/$battleId"
    }

    object Perspective : AppRoute("perspective_screen/{$ARG_BATTLE_ID}") {
        fun createRoute(battleId: Long): String = "perspective_screen/$battleId"
    }

    object Comment :
        AppRoute("comment_screen/{$ARG_PERSPECTIVE_ID}?$ARG_COMMENT_ID={$ARG_COMMENT_ID}") {
        fun createRoute(perspectiveId: Long, commentId: Long? = null): String =
            if (commentId == null) {
                "comment_screen/$perspectiveId"
            } else {
                "comment_screen/$perspectiveId?$ARG_COMMENT_ID=$commentId"
            }
    }

    companion object {
        const val ARG_BATTLE_ID = "battleId"
        const val ARG_PERSPECTIVE_ID = "perspectiveId"
        const val ARG_COMMENT_ID = "commentId"
        const val ARG_SHARE_KEY = "shareKey"
        const val ARG_NOTICE_EVENT_TAB = "noticeEventTab"
        const val ARG_NOTIFICATION_ID = "notificationId"
    }
}