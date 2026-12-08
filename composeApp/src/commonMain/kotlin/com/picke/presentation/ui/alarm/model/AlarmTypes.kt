package com.picke.presentation.ui.alarm.model

enum class AlarmCategory(val apiValue: String) {
    ALL("ALL"),
    CONTENT("CONTENT"),
    NOTICE("NOTICE"),
    EVENT("EVENT");

    companion object {
        fun from(value: String): AlarmCategory = entries.find { it.apiValue == value } ?: ALL
    }
}

enum class AlarmDetailCode {
    NEW_BATTLE,
    VOTE_RESULT,
    CREDIT_EARNED,
    COMMENT_LIKE,
    NEW_COMMENT,
    POLICY_CHANGE,
    PROMOTION,
    DAILY_MESSAGE,
    UNKNOWN;

    companion object {
        fun from(value: String): AlarmDetailCode = entries.find { it.name == value } ?: UNKNOWN
    }
}

sealed interface AlarmTarget {

    data class Battle(val battleId: Long) : AlarmTarget

    data class Comment(
        val perspectiveId: Long,
        val commentId: Long?
    ) : AlarmTarget

    data object TodayBattle : AlarmTarget

    data object Point : AlarmTarget

    data object NoticeEventDetail : AlarmTarget

    data object None : AlarmTarget
}