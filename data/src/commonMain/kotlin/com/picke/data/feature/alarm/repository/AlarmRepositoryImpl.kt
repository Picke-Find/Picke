package com.picke.data.feature.alarm.repository

import com.picke.data.common.model.toResult
import com.picke.data.common.network.apiCall
import com.picke.data.feature.alarm.datasource.AlarmApi
import com.picke.domain.feature.alarm.model.AlarmDetailBoard
import com.picke.domain.feature.alarm.model.AlarmPageBoard
import com.picke.domain.feature.alarm.repository.AlarmRepository

private const val ALARM_NOT_MIGRATED = "알림 화면을 옮길 때 구현"

internal class AlarmRepositoryImpl(
    private val alarmApi: AlarmApi
) : AlarmRepository {

    override suspend fun getAlarms(category: String, page: Int, size: Int): Result<AlarmPageBoard> =
        TODO(ALARM_NOT_MIGRATED)

    override suspend fun hasUnreadAlarms(category: String?): Result<Boolean> = apiCall {
        alarmApi.getUnreadExists(category)
            .toResult("미읽음 알림 여부를 불러오지 못했습니다.")
            .map { it.hasUnread }
    }

    override suspend fun getAlarmDetail(notificationId: Long): Result<AlarmDetailBoard> =
        TODO(ALARM_NOT_MIGRATED)

    override suspend fun readAlarm(notificationId: Long): Result<Unit> = TODO(ALARM_NOT_MIGRATED)

    override suspend fun readAllAlarms(): Result<Unit> = TODO(ALARM_NOT_MIGRATED)
}