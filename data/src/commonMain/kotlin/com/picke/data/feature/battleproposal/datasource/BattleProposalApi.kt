package com.picke.data.feature.battleproposal.datasource

import com.picke.data.common.model.BaseResponse
import com.picke.data.feature.battleproposal.model.BattleProposalRequestDto
import com.picke.data.feature.battleproposal.model.BattleProposalResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

internal class BattleProposalApi(
    private val httpClient: HttpClient
) {

    suspend fun submitBattleProposal(request: BattleProposalRequestDto): BaseResponse<BattleProposalResponseDto> =
        httpClient.post("api/v1/battles/proposals") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
}