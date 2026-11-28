package com.picke.data.feature.perspective.datasource

import com.picke.data.common.model.BaseResponse
import com.picke.data.feature.perspective.model.WeeklyBestPerspectiveResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get

internal class PerspectiveApi(
    private val httpClient: HttpClient
) {

    suspend fun getWeeklyBestPerspectives(): BaseResponse<WeeklyBestPerspectiveResponseDto> =
        httpClient.get("api/v1/perspectives/weekly-best").body()
}