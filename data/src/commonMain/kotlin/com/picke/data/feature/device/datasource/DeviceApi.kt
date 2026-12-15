package com.picke.data.feature.device.datasource

import com.picke.data.common.model.BaseResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.parameter

internal class DeviceApi(
    private val httpClient: HttpClient
) {

    suspend fun unregisterDevice(fcmToken: String): BaseResponse<Unit> =
        httpClient.delete("api/v1/devices") {
            parameter("fcmToken", fcmToken)
        }.body()
}