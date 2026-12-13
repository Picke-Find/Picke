package com.picke.data.feature.share.datasource

import com.picke.data.common.model.BaseResponse
import com.picke.data.feature.mypage.model.PhilosopherTypeDto
import com.picke.data.feature.share.model.ShareKeyDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get

internal class ShareApi(
    private val httpClient: HttpClient
) {

    suspend fun getPhilosopherTypeShareKey(): BaseResponse<ShareKeyDto> =
        httpClient.get("api/v1/share/recap").body()

    suspend fun getSharedPhilosopherType(shareKey: String): BaseResponse<PhilosopherTypeDto> =
        httpClient.get("api/v1/share/recap/$shareKey").body()
}