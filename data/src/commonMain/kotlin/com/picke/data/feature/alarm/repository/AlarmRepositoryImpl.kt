package com.picke.data.feature.alarm.repository

import com.picke.data.common.model.toResult
import com.picke.data.common.model.toUnitResult
import com.picke.data.common.network.apiCall
import com.picke.data.feature.alarm.datasource.AlarmApi
import com.picke.data.feature.alarm.model.toDomainModel
import com.picke.domain.common.model.CursorPageBoard
import com.picke.domain.feature.alarm.model.AlarmDetailBoard
import com.picke.domain.feature.alarm.model.AlarmItemBoard
import com.picke.domain.feature.alarm.repository.AlarmRepository

private const val FIRST_PAGE = 0

internal class AlarmRepositoryImpl(
    private val alarmApi: AlarmApi
) : AlarmRepository {

    override suspend fun getAlarms(
        category: String,
        cursor: String?,
        size: Int
    ): Result<CursorPageBoard<AlarmItemBoard>> = apiCall {
        val page = cursor?.toInt() ?: FIRST_PAGE
        alarmApi.getAlarms(
            category = category,
            page = page,
            size = size
        )
            .toResult("알림 목록을 불러오지 못했습니다.")
            .map { it.toDomainModel(page) }
    }

    override suspend fun hasUnreadAlarms(category: String?): Result<Boolean> = apiCall {
        alarmApi.getUnreadExists(category)
            .toResult("미읽음 알림 여부를 불러오지 못했습니다.")
            .map { it.hasUnread }
    }

    override suspend fun getAlarmDetail(notificationId: Long): Result<AlarmDetailBoard> = apiCall {
        alarmApi.getAlarmDetail(notificationId)
            .toResult("알림을 불러오지 못했습니다.")
            .map { it.toDomainModel() }
    }

    override suspend fun readAlarm(notificationId: Long): Result<Unit> = apiCall {
        alarmApi.readAlarm(notificationId)
            .toUnitResult("알림을 읽음으로 바꾸지 못했습니다.")
    }

    override suspend fun readAllAlarms(): Result<Unit> = apiCall {
        alarmApi.readAllAlarms()
            .toUnitResult("알림을 모두 읽음으로 바꾸지 못했습니다.")
    }
}