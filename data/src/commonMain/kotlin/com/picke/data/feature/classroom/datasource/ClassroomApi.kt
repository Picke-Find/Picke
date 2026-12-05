package com.picke.data.feature.classroom.datasource

import com.picke.data.common.model.BaseResponse
import com.picke.data.feature.classroom.model.ClassTicketPreviewResponseDto
import com.picke.data.feature.classroom.model.ClassTicketResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

internal class ClassroomApi(
    private val httpClient: HttpClient
) {

    suspend fun getMyClassTicket(): BaseResponse<ClassTicketResponseDto> =
        httpClient.get("api/v1/class-tickets/me").body()

    suspend fun previewClassTicket(code: String): BaseResponse<ClassTicketPreviewResponseDto> =
        httpClient.get("api/v1/class-tickets/preview") {
            parameter("code", code)
        }.body()
}