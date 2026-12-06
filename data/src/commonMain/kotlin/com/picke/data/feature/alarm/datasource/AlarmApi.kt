package com.picke.data.feature.alarm.datasource

import com.picke.data.common.model.BaseResponse
import com.picke.data.feature.alarm.model.AlarmPageDto
import com.picke.data.feature.alarm.model.AlarmUnreadDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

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
}