package com.picke.domain.feature.alarm.usecase

import com.picke.domain.common.model.CursorPageBoard
import com.picke.domain.feature.alarm.model.AlarmItemBoard
import com.picke.domain.feature.alarm.repository.AlarmRepository

class GetAlarmsUseCase(
    private val alarmRepository: AlarmRepository
) {
    suspend operator fun invoke(
        category: String,
        cursor: String?,
        size: Int
    ): Result<CursorPageBoard<AlarmItemBoard>> {
        return alarmRepository.getAlarms(category, cursor, size)
    }
}