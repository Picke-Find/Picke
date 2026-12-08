package com.picke.data.feature.todaybattle.datasource

import com.picke.data.common.model.BaseResponse
import com.picke.data.feature.todaybattle.model.TodayBattleResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get

internal class TodayBattleApi(
    private val httpClient: HttpClient
) {

    suspend fun getTodayBattles(): BaseResponse<TodayBattleResponseDto> =
        httpClient.get("api/v1/battles/today").body()
}