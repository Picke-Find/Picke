package com.picke.domain.feature.alarm.repository

import com.picke.domain.common.model.CursorPageBoard
import com.picke.domain.feature.alarm.model.AlarmDetailBoard
import com.picke.domain.feature.alarm.model.AlarmItemBoard

interface AlarmRepository {
    suspend fun getAlarms(
        category: String,
        cursor: String?,
        size: Int
    ): Result<CursorPageBoard<AlarmItemBoard>>
    suspend fun hasUnreadAlarms(category: String? = null): Result<Boolean>
    suspend fun getAlarmDetail(notificationId: Long): Result<AlarmDetailBoard>
    suspend fun readAlarm(notificationId: Long): Result<Unit>
    suspend fun readAllAlarms(): Result<Unit>
}