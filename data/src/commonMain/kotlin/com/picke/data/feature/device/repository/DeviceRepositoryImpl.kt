package com.picke.data.feature.device.repository

import com.picke.data.common.model.toUnitResult
import com.picke.data.common.network.apiCall
import com.picke.data.feature.device.datasource.DeviceApi
import com.picke.data.feature.device.model.DeviceRegisterRequestDto
import com.picke.domain.feature.device.repository.DeviceRepository

internal class DeviceRepositoryImpl(
    private val deviceApi: DeviceApi,
    private val devicePlatform: String?
) : DeviceRepository {

    override suspend fun registerDevice(fcmToken: String): Result<Unit> = apiCall {
        val platform = checkNotNull(devicePlatform) { "푸시 기기를 등록하지 않는 플랫폼입니다." }
        val request = DeviceRegisterRequestDto(fcmToken = fcmToken, platform = platform)
        deviceApi.registerDevice(request)
            .toUnitResult("푸시 기기를 등록하지 못했습니다.")
    }

    override suspend fun unregisterDevice(fcmToken: String): Result<Unit> = apiCall {
        deviceApi.unregisterDevice(fcmToken)
            .toUnitResult("푸시 기기 등록을 해제하지 못했습니다.")
    }
}