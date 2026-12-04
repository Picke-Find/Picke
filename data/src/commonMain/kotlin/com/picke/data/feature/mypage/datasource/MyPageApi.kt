package com.picke.data.feature.mypage.datasource

import com.picke.data.common.model.BaseResponse
import com.picke.data.feature.mypage.model.CreditHistoryPageResponseDto
import com.picke.data.feature.mypage.model.MyBattleRecordPageResponseDto
import com.picke.data.feature.mypage.model.MyContentActivityPageResponseDto
import com.picke.data.feature.mypage.model.MyPageInfoDto
import com.picke.data.feature.mypage.model.NotificationSettingsDto
import com.picke.data.feature.mypage.model.UpdateNotificationSettingsRequestDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.patch
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

internal class MyPageApi(
    private val httpClient: HttpClient
) {

    suspend fun getMyBattleRecords(
        offset: Int?,
        size: Int
    ): BaseResponse<MyBattleRecordPageResponseDto> = httpClient.get("api/v1/me/battle-records") {
        parameter("offset", offset)
        parameter("size", size)
    }.body()

    suspend fun getMyContentActivities(
        offset: Int?,
        size: Int,
        activityType: String
    ): BaseResponse<MyContentActivityPageResponseDto> = httpClient.get("api/v1/me/content-activities") {
        parameter("offset", offset)
        parameter("size", size)
        parameter("activity_type", activityType)
    }.body()

    suspend fun getMyPageInfo(): BaseResponse<MyPageInfoDto> =
        httpClient.get("api/v1/me/mypage").body()

    suspend fun getNotificationSettings(): BaseResponse<NotificationSettingsDto> =
        httpClient.get("api/v1/me/notification-settings").body()

    suspend fun updateNotificationSettings(request: UpdateNotificationSettingsRequestDto): BaseResponse<NotificationSettingsDto> =
        httpClient.patch("api/v1/me/notification-settings") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()

    suspend fun getCreditHistory(
        offset: Int?,
        size: Int
    ): BaseResponse<CreditHistoryPageResponseDto> = httpClient.get("api/v1/me/credits/history") {
        parameter("offset", offset)
        parameter("size", size)
    }.body()
}