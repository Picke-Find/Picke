package com.picke.data.feature.vote.datasource

import com.picke.data.common.model.BaseResponse
import com.picke.data.feature.vote.model.VoteRequestDto
import com.picke.data.feature.vote.model.VoteResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

internal class VoteApi(
    private val httpClient: HttpClient
) {

    suspend fun submitPreVote(
        battleId: Long,
        request: VoteRequestDto
    ): BaseResponse<VoteResponseDto> = httpClient.post("api/v1/battles/$battleId/votes/pre") {
        contentType(ContentType.Application.Json)
        setBody(request)
    }.body()

    suspend fun submitPostVote(
        battleId: Long,
        request: VoteRequestDto
    ): BaseResponse<VoteResponseDto> = httpClient.post("api/v1/battles/$battleId/votes/post") {
        contentType(ContentType.Application.Json)
        setBody(request)
    }.body()
}