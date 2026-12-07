package com.picke.data.feature.attendance.model

import com.picke.domain.feature.attendance.model.AttendanceBoard
import com.picke.domain.feature.attendance.model.WeeklyAttendance
import com.picke.domain.feature.attendance.model.WeeklyAttendanceDay
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AttendanceDto(
    @SerialName("user_tag") val userTag: String?,
    @SerialName("attended_at") val attendedAt: String?,
    @SerialName("points_earned") val pointsEarned: Int,
    @SerialName("streak_bonus_earned") val streakBonusEarned: Boolean,
    @SerialName("streak_bonus_points") val streakBonusPoints: Int,
    @SerialName("consecutive_days") val consecutiveDays: Int,
    @SerialName("total_points") val totalPoints: Int
)

@Serializable
data class WeeklyAttendanceDto(
    @SerialName("user_tag") val userTag: String?,
    @SerialName("week_start_date") val weekStartDate: String,
    @SerialName("consecutive_days") val consecutiveDays: Int,
    @SerialName("is_streak_achieved") val isStreakAchieved: Boolean,
    @SerialName("weekly_attendance") val weeklyAttendance: List<WeeklyAttendanceDayDto>,
    @SerialName("streak_reward_points") val streakRewardPoints: Int
)

@Serializable
data class WeeklyAttendanceDayDto(
    val day: String,
    val date: String,
    val status: String,
    val points: Int
)

fun AttendanceDto.toDomainModel(): AttendanceBoard =
    AttendanceBoard(
        userTag = userTag,
        attendedAt = attendedAt,
        pointsEarned = pointsEarned,
        streakBonusEarned = streakBonusEarned,
        streakBonusPoints = streakBonusPoints,
        consecutiveDays = consecutiveDays,
        totalPoints = totalPoints
    )

fun WeeklyAttendanceDto.toDomainModel(): WeeklyAttendance =
    WeeklyAttendance(
        userTag = userTag,
        weekStartDate = weekStartDate,
        consecutiveDays = consecutiveDays,
        isStreakAchieved = isStreakAchieved,
        days = weeklyAttendance.map { it.toDomainModel() },
        streakRewardPoints = streakRewardPoints
    )

private fun WeeklyAttendanceDayDto.toDomainModel(): WeeklyAttendanceDay =
    WeeklyAttendanceDay(
        day = day,
        date = date,
        status = status,
        points = points
    )