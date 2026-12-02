package com.picke.data.feature.comment.datasource

import com.picke.data.common.model.BaseResponse
import com.picke.data.feature.comment.model.CommentListResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

internal class CommentApi(
    private val httpClient: HttpClient
) {

    suspend fun getComments(
        perspectiveId: Long,
        cursor: String?,
        size: Int
    ): BaseResponse<CommentListResponseDto> =
        httpClient.get("api/v1/perspectives/$perspectiveId/comments/labeled") {
            parameter("cursor", cursor)
            parameter("size", size)
        }.body()
}