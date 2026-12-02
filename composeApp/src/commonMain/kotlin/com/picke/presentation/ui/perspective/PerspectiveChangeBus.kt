package com.picke.presentation.ui.perspective

import com.picke.presentation.ui.perspective.model.PerspectiveChange
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

class PerspectiveChangeBus {
    private val _changes = MutableSharedFlow<PerspectiveChange>()
    val changes: SharedFlow<PerspectiveChange> = _changes.asSharedFlow()

    suspend fun send(change: PerspectiveChange) {
        _changes.emit(change)
    }
}