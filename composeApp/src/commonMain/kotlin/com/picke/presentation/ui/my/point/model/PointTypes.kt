package com.picke.presentation.ui.my.point.model

enum class PointCreditType {
    TODAY_CREDIT,
    ATTENDANCE_STREAK,
    DEFAULT_CREDIT,
    BATTLE_ENTRY,
    MAJORITY_WIN,
    BEST_COMMENT,
    FREE_CHARGE,
    TOPIC_SUGGEST,
    TOPIC_ADOPTED,
    UNKNOWN;

    companion object {
        fun from(value: String): PointCreditType = entries.find { it.name == value } ?: UNKNOWN
    }
}