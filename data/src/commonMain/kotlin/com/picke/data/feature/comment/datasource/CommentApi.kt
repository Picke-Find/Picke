package com.picke.data.feature.comment.datasource

import com.picke.data.common.model.BaseResponse
import com.picke.data.feature.comment.model.CommentCreateResponseDto
import com.picke.data.feature.comment.model.CommentLikeToggleResponseDto
import com.picke.data.feature.comment.model.CommentListResponseDto
import com.picke.data.feature.comment.model.CommentRequestDto
import com.picke.data.feature.comment.model.CommentUpdateResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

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

    suspend fun createComment(
        perspectiveId: Long,
        request: CommentRequestDto
    ): BaseResponse<CommentCreateResponseDto> =
        httpClient.post("api/v1/perspectives/$perspectiveId/comments") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()

    suspend fun updateComment(
        perspectiveId: Long,
        commentId: Long,
        request: CommentRequestDto
    ): BaseResponse<CommentUpdateResponseDto> =
        httpClient.patch("api/v1/perspectives/$perspectiveId/comments/$commentId") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()

    suspend fun deleteComment(perspectiveId: Long, commentId: Long): BaseResponse<String> =
        httpClient.delete("api/v1/perspectives/$perspectiveId/comments/$commentId").body()

    suspend fun likeComment(commentId: Long): BaseResponse<CommentLikeToggleResponseDto> =
        httpClient.post("api/v1/comments/$commentId/likes").body()

    suspend fun unlikeComment(commentId: Long): BaseResponse<CommentLikeToggleResponseDto> =
        httpClient.delete("api/v1/comments/$commentId/likes").body()

    suspend fun reportComment(perspectiveId: Long, commentId: Long): BaseResponse<String> =
        httpClient.post("api/v1/perspectives/$perspectiveId/comments/$commentId/reports").body()
}