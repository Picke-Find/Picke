package com.picke.data.feature.perspective.datasource

import com.picke.data.common.model.BaseResponse
import com.picke.data.feature.perspective.model.MyPerspectiveResponseDto
import com.picke.data.feature.perspective.model.PerspectivePageDto
import com.picke.data.feature.perspective.model.WeeklyBestPerspectiveResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

internal class PerspectiveApi(
    private val httpClient: HttpClient
) {

    suspend fun getPerspectives(
        battleId: Long,
        cursor: String?,
        size: Int,
        optionId: Long?,
        sort: String
    ): BaseResponse<PerspectivePageDto> = httpClient.get("api/v1/battles/$battleId/perspectives") {
        parameter("cursor", cursor)
        parameter("size", size)
        parameter("optionId", optionId)
        parameter("sort", sort)
    }.body()

    suspend fun getMyPerspectives(battleId: Long): BaseResponse<List<MyPerspectiveResponseDto>> =
        httpClient.get("api/v1/battles/$battleId/perspectives/me").body()

    suspend fun getWeeklyBestPerspectives(): BaseResponse<WeeklyBestPerspectiveResponseDto> =
        httpClient.get("api/v1/perspectives/weekly-best").body()
}