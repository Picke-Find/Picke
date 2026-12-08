package com.picke.domain.feature.attendance.model

data class AttendanceBoard(
    val userTag: String?,
    val attendedAt: String?,
    val pointsEarned: Int,
    val streakBonusEarned: Boolean,
    val streakBonusPoints: Int,
    val consecutiveDays: Int,
    val totalPoints: Int
)

data class WeeklyAttendance(
    val userTag: String?,
    val weekStartDate: String,
    val consecutiveDays: Int,
    val isStreakAchieved: Boolean,
    val days: List<WeeklyAttendanceDay>,
    val streakRewardPoints: Int
)

data class WeeklyAttendanceDay(
    val day: String,
    val date: String,
    val status: String,
    val points: Int
)