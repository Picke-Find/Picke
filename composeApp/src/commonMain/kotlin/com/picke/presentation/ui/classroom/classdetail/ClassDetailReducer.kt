package com.picke.presentation.ui.classroom.classdetail

import com.picke.presentation.ui.classroom.classdetail.model.ClassDetailMutation
import com.picke.presentation.ui.classroom.classdetail.model.ClassDetailUiAction
import com.picke.presentation.ui.classroom.classdetail.model.ClassDetailUiState

internal fun reduce(state: ClassDetailUiState, action: ClassDetailUiAction): ClassDetailUiState =
    when (action) {
        is ClassDetailUiAction.SideEffectOnly -> state
    }

internal fun reduce(state: ClassDetailUiState, mutation: ClassDetailMutation): ClassDetailUiState =
    when (mutation) {
        is ClassDetailMutation.ClassDetailLoaded -> {
            state.copy(isLoading = false, classInfo = mutation.classInfo, battle = mutation.battle)
        }

        ClassDetailMutation.ClassDetailLoadFailed -> {
            state.copy(isLoading = false, classInfo = null, battle = null)
        }
    }