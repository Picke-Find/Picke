package com.picke.domain.feature.attendance.repository

import com.picke.domain.feature.attendance.model.AttendanceBoard
import com.picke.domain.feature.attendance.model.WeeklyAttendance

interface AttendanceRepository {

    suspend fun getWeeklyAttendance(): Result<WeeklyAttendance>

    suspend fun checkAttendance(): Result<AttendanceBoard>
}