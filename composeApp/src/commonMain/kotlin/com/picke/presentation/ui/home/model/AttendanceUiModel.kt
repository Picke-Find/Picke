package com.picke.presentation.ui.home.model

import com.picke.domain.feature.attendance.model.WeeklyAttendance
import com.picke.domain.feature.attendance.model.WeeklyAttendanceDay

data class AttendanceUiModel(
    val consecutiveDays: Int,
    val isStreakAchieved: Boolean,
    val earnedPoints: Int,
    val streakRewardPoints: Int,
    val days: List<AttendanceDayUiModel>
)

fun WeeklyAttendance.toUiModel(): AttendanceUiModel? {
    val attendedFlags = days.map { it.isAttended() }
    val todayIndex = attendedFlags.lastIndexOf(true)
    val today = days.getOrNull(todayIndex) ?: return null
    val hasMissedDay = attendedFlags.take(todayIndex).contains(false)

    return AttendanceUiModel(
        consecutiveDays = consecutiveDays,
        isStreakAchieved = isStreakAchieved,
        earnedPoints = today.points,
        streakRewardPoints = streakRewardPoints,
        days = days.mapIndexed { index, day ->
            when {
                attendedFlags[index] -> AttendanceDayUiModel.Attended(day.points)
                index < todayIndex -> AttendanceDayUiModel.Missed
                index == days.lastIndex && !hasMissedDay -> AttendanceDayUiModel.Reward
                else -> AttendanceDayUiModel.Upcoming
            }
        }
    )
}

private fun WeeklyAttendanceDay.isAttended(): Boolean =
    WeeklyAttendanceStatus.from(status) == WeeklyAttendanceStatus.ATTENDED