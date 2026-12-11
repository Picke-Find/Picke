package com.picke.presentation.navigation

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

sealed interface AppRoute {

    @Serializable
    @SerialName("login")
    data object Login : AppRoute

    @Serializable
    @SerialName("home")
    data object Home : AppRoute

    @Serializable
    @SerialName("explore")
    data object Explore : AppRoute

    @Serializable
    @SerialName("today-battle")
    data object TodayBattle : AppRoute

    @Serializable
    @SerialName("class")
    data object Class : AppRoute

    @Serializable
    @SerialName("my")
    data object My : AppRoute

    @Serializable
    @SerialName("alarm")
    data object Alarm : AppRoute

    @Serializable
    @SerialName("setting")
    data object Setting : AppRoute

    @Serializable
    @SerialName("setting-alarm")
    data object SettingAlarm : AppRoute

    @Serializable
    @SerialName("withdraw")
    data object Withdraw : AppRoute

    @Serializable
    @SerialName("point")
    data object Point : AppRoute

    @Serializable
    @SerialName("battle-proposal")
    data object BattleProposal : AppRoute

    @Serializable
    @SerialName("philosopher-type")
    data object PhilosopherType : AppRoute

    @Serializable
    @SerialName("shared-philosopher-type")
    data class SharedPhilosopherType(val shareKey: String) : AppRoute

    @Serializable
    @SerialName("discussion-history")
    data object DiscussionHistory : AppRoute

    @Serializable
    @SerialName("content-history")
    data object ContentHistory : AppRoute

    @Serializable
    @SerialName("ticket")
    data object Ticket : AppRoute

    @Serializable
    @SerialName("ticket-register")
    data object TicketRegister : AppRoute

    @Serializable
    @SerialName("ticket-register-complete")
    data object TicketRegisterComplete : AppRoute

    @Serializable
    @SerialName("my-class")
    data object MyClass : AppRoute

    @Serializable
    @SerialName("class-create")
    data object ClassCreate : AppRoute

    @Serializable
    @SerialName("class-battle-preview")
    data class ClassBattlePreview(val battleId: Long) : AppRoute

    @Serializable
    @SerialName("class-detail")
    data class ClassDetail(val classId: Long) : AppRoute

    @Serializable
    @SerialName("class-edit")
    data class ClassEdit(val classId: Long) : AppRoute

    @Serializable
    @SerialName("class-join")
    data object ClassJoin : AppRoute

    @Serializable
    @SerialName("class-member")
    data class ClassMember(val classId: Long) : AppRoute

    @Serializable
    @SerialName("class-share")
    data class ClassShare(val classId: Long) : AppRoute

    @Serializable
    @SerialName("class-debate")
    data class ClassDebate(val classId: Long) : AppRoute

    @Serializable
    @SerialName("class-pre-vote")
    data class ClassPreVote(val classId: Long) : AppRoute

    @Serializable
    @SerialName("class-post-vote")
    data class ClassPostVote(val classId: Long) : AppRoute

    @Serializable
    @SerialName("class-vote-result")
    data class ClassVoteResult(val classId: Long) : AppRoute

    @Serializable
    @SerialName("class-result")
    data class ClassResult(val classId: Long) : AppRoute

    @Serializable
    @SerialName("class-my-opinion")
    data class ClassMyOpinion(val classId: Long) : AppRoute

    @Serializable
    @SerialName("notice-event")
    data class NoticeEvent(val noticeEventTab: String? = null) : AppRoute

    @Serializable
    @SerialName("notice-event-detail")
    data class NoticeEventDetail(
        val noticeEventTab: String,
        val notificationId: Long
    ) : AppRoute

    @Serializable
    @SerialName("battle-routing")
    data class BattleRouting(val battleId: Long) : AppRoute

    @Serializable
    @SerialName("pre-vote")
    data class PreVote(val battleId: Long) : AppRoute

    @Serializable
    @SerialName("scenario")
    data class Scenario(
        val battleId: Long,
        val classId: Long? = null
    ) : AppRoute

    @Serializable
    @SerialName("post-vote")
    data class PostVote(val battleId: Long) : AppRoute

    @Serializable
    @SerialName("perspective")
    data class Perspective(
        val battleId: Long,
        val classId: Long? = null
    ) : AppRoute

    @Serializable
    @SerialName("comment")
    data class Comment(
        val perspectiveId: Long,
        val commentId: Long? = null,
        val classId: Long? = null
    ) : AppRoute
}