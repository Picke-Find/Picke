package com.picke.data.feature.scenario.datasource

import com.picke.data.common.model.BaseResponse
import com.picke.data.feature.scenario.model.ScenarioResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get

internal class ScenarioApi(
    private val httpClient: HttpClient
) {

    suspend fun getScenario(battleId: String): BaseResponse<ScenarioResponseDto> =
        httpClient.get("api/v1/battles/$battleId/scenario").body()
}