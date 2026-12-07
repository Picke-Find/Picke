package com.picke.data.feature.alarm.datasource

import com.picke.data.common.model.BaseResponse
import com.picke.data.feature.alarm.model.AlarmDetailDto
import com.picke.data.feature.alarm.model.AlarmPageDto
import com.picke.data.feature.alarm.model.AlarmUnreadDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.patch

internal class AlarmApi(
    private val httpClient: HttpClient
) {

    suspend fun getAlarms(
        category: String,
        page: Int,
        size: Int
    ): BaseResponse<AlarmPageDto> = httpClient.get("api/v1/notifications") {
        parameter("category", category)
        parameter("page", page)
        parameter("size", size)
    }.body()

    suspend fun getUnreadExists(category: String?): BaseResponse<AlarmUnreadDto> =
        httpClient.get("api/v1/notifications/unread") {
            parameter("category", category)
        }.body()

    suspend fun getAlarmDetail(notificationId: Long): BaseResponse<AlarmDetailDto> =
        httpClient.get("api/v1/notifications/$notificationId").body()

    suspend fun readAlarm(notificationId: Long): BaseResponse<String> =
        httpClient.patch("api/v1/notifications/$notificationId/read").body()

    suspend fun readAllAlarms(): BaseResponse<AlarmUnreadDto> =
        httpClient.patch("api/v1/notifications/read-all").body()
}