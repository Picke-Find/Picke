package com.picke.data.feature.home.datasource

import com.picke.data.common.model.BaseResponse
import com.picke.data.feature.home.model.HomeResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get

internal class HomeApi(
    private val httpClient: HttpClient
) {

    suspend fun getHomeData(): BaseResponse<HomeResponseDto> = httpClient.get("api/v1/home").body()
}