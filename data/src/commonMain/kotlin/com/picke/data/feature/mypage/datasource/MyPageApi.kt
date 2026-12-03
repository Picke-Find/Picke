package com.picke.data.feature.mypage.datasource

import com.picke.data.common.model.BaseResponse
import com.picke.data.feature.mypage.model.MyPageInfoDto
import com.picke.data.feature.mypage.model.NotificationSettingsDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get

internal class MyPageApi(
    private val httpClient: HttpClient
) {

    suspend fun getMyPageInfo(): BaseResponse<MyPageInfoDto> =
        httpClient.get("api/v1/me/mypage").body()

    suspend fun getNotificationSettings(): BaseResponse<NotificationSettingsDto> =
        httpClient.get("api/v1/me/notification-settings").body()
}