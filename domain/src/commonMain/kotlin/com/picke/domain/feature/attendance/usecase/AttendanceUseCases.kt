package com.picke.domain.feature.attendance.usecase

data class AttendanceUseCases(
    val getWeeklyAttendanceUseCase: GetWeeklyAttendanceUseCase,
    val checkAttendanceUseCase: CheckAttendanceUseCase
)