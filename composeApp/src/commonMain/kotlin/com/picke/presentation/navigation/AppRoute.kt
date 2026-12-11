package com.picke.presentation.navigation

import kotlinx.serialization.Serializable

sealed interface AppRoute {

    @Serializable
    data object Login : AppRoute

    @Serializable
    data object Home : AppRoute

    @Serializable
    data object Explore : AppRoute

    @Serializable
    data object TodayBattle : AppRoute

    @Serializable
    data object Class : AppRoute

    @Serializable
    data object My : AppRoute

    @Serializable
    data object Alarm : AppRoute

    @Serializable
    data object Setting : AppRoute

    @Serializable
    data object SettingAlarm : AppRoute

    @Serializable
    data object Withdraw : AppRoute

    @Serializable
    data object Point : AppRoute

    @Serializable
    data object BattleProposal : AppRoute

    @Serializable
    data object PhilosopherType : AppRoute

    @Serializable
    data class SharedPhilosopherType(val shareKey: String) : AppRoute

    @Serializable
    data object DiscussionHistory : AppRoute

    @Serializable
    data object ContentHistory : AppRoute

    @Serializable
    data object Ticket : AppRoute

    @Serializable
    data object TicketRegister : AppRoute

    @Serializable
    data object TicketRegisterComplete : AppRoute

    @Serializable
    data object MyClass : AppRoute

    @Serializable
    data object ClassCreate : AppRoute

    @Serializable
    data class ClassBattlePreview(val battleId: Long) : AppRoute

    @Serializable
    data class ClassDetail(val classId: Long) : AppRoute

    @Serializable
    data class ClassEdit(val classId: Long) : AppRoute

    @Serializable
    data object ClassJoin : AppRoute

    @Serializable
    data class ClassMember(val classId: Long) : AppRoute

    @Serializable
    data class ClassShare(val classId: Long) : AppRoute

    @Serializable
    data class ClassDebate(val classId: Long) : AppRoute

    @Serializable
    data class ClassPreVote(val classId: Long) : AppRoute

    @Serializable
    data class ClassPostVote(val classId: Long) : AppRoute

    @Serializable
    data class ClassVoteResult(val classId: Long) : AppRoute

    @Serializable
    data class ClassResult(val classId: Long) : AppRoute

    @Serializable
    data class ClassMyOpinion(val classId: Long) : AppRoute

    @Serializable
    data class NoticeEvent(val noticeEventTab: String? = null) : AppRoute

    @Serializable
    data class NoticeEventDetail(
        val noticeEventTab: String,
        val notificationId: Long
    ) : AppRoute

    @Serializable
    data class BattleRouting(val battleId: Long) : AppRoute

    @Serializable
    data class PreVote(val battleId: Long) : AppRoute

    @Serializable
    data class Scenario(
        val battleId: Long,
        val classId: Long? = null
    ) : AppRoute

    @Serializable
    data class PostVote(val battleId: Long) : AppRoute

    @Serializable
    data class Perspective(
        val battleId: Long,
        val classId: Long? = null
    ) : AppRoute

    @Serializable
    data class Comment(
        val perspectiveId: Long,
        val commentId: Long? = null,
        val classId: Long? = null
    ) : AppRoute
}