package com.picke.presentation.ui.classroom.myclass

import com.picke.presentation.ui.classroom.myclass.model.MyClassMutation
import com.picke.presentation.ui.classroom.myclass.model.MyClassUiAction
import com.picke.presentation.ui.classroom.myclass.model.MyClassUiState

internal fun reduce(state: MyClassUiState, action: MyClassUiAction): MyClassUiState =
    when (action) {
        is MyClassUiAction.SideEffectOnly -> state

        is MyClassUiAction.FilterSelect -> state.copy(selectedFilter = action.filter)
    }

internal fun reduce(state: MyClassUiState, mutation: MyClassMutation): MyClassUiState =
    when (mutation) {
        is MyClassMutation.ClassesLoaded -> {
            state.copy(isLoading = false, classes = mutation.classes)
        }

        MyClassMutation.ClassesLoadFailed -> state.copy(isLoading = false, classes = null)
    }