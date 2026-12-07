package com.picke.presentation.ui.alarm

import com.picke.presentation.ui.alarm.model.AlarmChange
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

class AlarmChangeBus {
    private val _changes = MutableSharedFlow<AlarmChange>()
    val changes: SharedFlow<AlarmChange> = _changes.asSharedFlow()

    suspend fun send(change: AlarmChange) {
        _changes.emit(change)
    }
}