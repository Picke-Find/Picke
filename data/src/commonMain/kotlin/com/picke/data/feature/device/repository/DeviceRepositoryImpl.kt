package com.picke.data.feature.device.repository

import com.picke.domain.feature.device.repository.DeviceRepository

private const val PUSH_NOT_MIGRATED = "푸시 알림을 옮길 때 구현"

internal class DeviceRepositoryImpl : DeviceRepository {

    override suspend fun registerDevice(fcmToken: String): Result<Unit> = TODO(PUSH_NOT_MIGRATED)

    override suspend fun unregisterDevice(fcmToken: String): Result<Unit> = TODO(PUSH_NOT_MIGRATED)
}