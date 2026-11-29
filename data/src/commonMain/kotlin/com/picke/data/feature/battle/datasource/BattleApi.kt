package com.picke.data.feature.battle.datasource

import com.picke.data.common.model.BaseResponse
import com.picke.data.feature.battle.model.BattleDetailDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get

internal class BattleApi(
    private val httpClient: HttpClient
) {

    suspend fun getBattleDetail(battleId: Long): BaseResponse<BattleDetailDto> =
        httpClient.get("api/v1/battles/$battleId").body()
}