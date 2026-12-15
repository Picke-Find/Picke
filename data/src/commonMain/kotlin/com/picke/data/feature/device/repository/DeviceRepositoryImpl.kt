package com.picke.data.feature.device.repository

import com.picke.data.common.model.toUnitResult
import com.picke.data.common.network.apiCall
import com.picke.data.feature.device.datasource.DeviceApi
import com.picke.domain.feature.device.repository.DeviceRepository

private const val PUSH_NOT_MIGRATED = "푸시 알림을 옮길 때 구현"

internal class DeviceRepositoryImpl(
    private val deviceApi: DeviceApi
) : DeviceRepository {

    override suspend fun registerDevice(fcmToken: String): Result<Unit> = TODO(PUSH_NOT_MIGRATED)

    override suspend fun unregisterDevice(fcmToken: String): Result<Unit> = apiCall {
        deviceApi.unregisterDevice(fcmToken)
            .toUnitResult("푸시 기기 등록을 해제하지 못했습니다.")
    }
}