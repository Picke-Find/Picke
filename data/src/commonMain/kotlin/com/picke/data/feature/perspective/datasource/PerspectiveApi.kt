package com.picke.data.feature.perspective.datasource

import com.picke.data.common.model.BaseResponse
import com.picke.data.feature.perspective.model.MyPerspectiveResponseDto
import com.picke.data.feature.perspective.model.PerspectiveCreateResponseDto
import com.picke.data.feature.perspective.model.PerspectiveDetailResponseDto
import com.picke.data.feature.perspective.model.PerspectiveLikeToggleResponseDto
import com.picke.data.feature.perspective.model.PerspectivePageDto
import com.picke.data.feature.perspective.model.PerspectiveRequestDto
import com.picke.data.feature.perspective.model.PerspectiveUpdateResponseDto
import com.picke.data.feature.perspective.model.WeeklyBestPerspectiveResponseDto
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

    suspend fun getPerspective(perspectiveId: Long): BaseResponse<PerspectiveDetailResponseDto> =
        httpClient.get("api/v1/perspectives/$perspectiveId").body()

    suspend fun getWeeklyBestPerspectives(): BaseResponse<WeeklyBestPerspectiveResponseDto> =
        httpClient.get("api/v1/perspectives/weekly-best").body()

    suspend fun createPerspective(
        battleId: Long,
        request: PerspectiveRequestDto
    ): BaseResponse<PerspectiveCreateResponseDto> =
        httpClient.post("api/v1/battles/$battleId/perspectives") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()

    suspend fun updatePerspective(
        perspectiveId: Long,
        request: PerspectiveRequestDto
    ): BaseResponse<PerspectiveUpdateResponseDto> =
        httpClient.patch("api/v1/perspectives/$perspectiveId") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()

    suspend fun deletePerspective(perspectiveId: Long): BaseResponse<String> =
        httpClient.delete("api/v1/perspectives/$perspectiveId").body()

    suspend fun likePerspective(perspectiveId: Long): BaseResponse<PerspectiveLikeToggleResponseDto> =
        httpClient.post("api/v1/perspectives/$perspectiveId/likes").body()

    suspend fun unlikePerspective(perspectiveId: Long): BaseResponse<PerspectiveLikeToggleResponseDto> =
        httpClient.delete("api/v1/perspectives/$perspectiveId/likes").body()

    suspend fun reportPerspective(perspectiveId: Long): BaseResponse<String> =
        httpClient.post("api/v1/perspectives/$perspectiveId/reports").body()

    suspend fun getClassPerspectives(
        classId: Long,
        cursor: String?,
        size: Int,
        optionId: Long?,
        sort: String
    ): BaseResponse<PerspectivePageDto> =
        httpClient.get("api/v1/classes/$classId/battle/perspectives") {
            parameter("cursor", cursor)
            parameter("size", size)
            parameter("optionId", optionId)
            parameter("sort", sort)
        }.body()

    suspend fun getClassMyPerspectives(
        classId: Long
    ): BaseResponse<List<MyPerspectiveResponseDto>> =
        httpClient.get("api/v1/classes/$classId/battle/perspectives/me").body()

    suspend fun createClassPerspective(
        classId: Long,
        request: PerspectiveRequestDto
    ): BaseResponse<PerspectiveCreateResponseDto> =
        httpClient.post("api/v1/classes/$classId/battle/perspectives") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
}