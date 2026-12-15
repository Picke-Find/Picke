package com.picke.data.feature.device.datasource

import com.picke.data.common.model.BaseResponse
import com.picke.data.feature.device.model.DeviceRegisterRequestDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

internal class DeviceApi(
    private val httpClient: HttpClient
) {

    suspend fun registerDevice(request: DeviceRegisterRequestDto): BaseResponse<Unit> =
        httpClient.post("api/v1/devices") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()

    suspend fun unregisterDevice(fcmToken: String): BaseResponse<Unit> =
        httpClient.delete("api/v1/devices") {
            parameter("fcmToken", fcmToken)
        }.body()
}