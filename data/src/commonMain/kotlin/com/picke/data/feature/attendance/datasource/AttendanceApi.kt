package com.picke.data.feature.attendance.datasource

import com.picke.data.common.model.BaseResponse
import com.picke.data.feature.attendance.model.AttendanceDto
import com.picke.data.feature.attendance.model.WeeklyAttendanceDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post

internal class AttendanceApi(
    private val httpClient: HttpClient
) {

    suspend fun getWeeklyAttendance(): BaseResponse<WeeklyAttendanceDto> =
        httpClient.get("api/v1/attendance/weekly").body()

    suspend fun checkAttendance(): BaseResponse<AttendanceDto> =
        httpClient.post("api/v1/attendance/check").body()
}