package com.picke.presentation.ui.classroom

import com.picke.presentation.ui.classroom.model.ClassChange
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

class ClassChangeBus {
    private val _changes = MutableSharedFlow<ClassChange>()
    val changes: SharedFlow<ClassChange> = _changes.asSharedFlow()

    suspend fun send(change: ClassChange) {
        _changes.emit(change)
    }
}