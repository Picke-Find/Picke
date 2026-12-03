package com.picke.data.feature.explore.datasource

import com.picke.data.common.model.BaseResponse
import com.picke.data.feature.explore.model.ExplorePageResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

internal class ExploreApi(
    private val httpClient: HttpClient
) {

    suspend fun searchBattles(
        category: String?,
        sort: String,
        offset: Int?,
        size: Int
    ): BaseResponse<ExplorePageResponseDto> = httpClient.get("api/v1/search/battles") {
        parameter("category", category)
        parameter("sort", sort)
        parameter("offset", offset)
        parameter("size", size)
    }.body()
}