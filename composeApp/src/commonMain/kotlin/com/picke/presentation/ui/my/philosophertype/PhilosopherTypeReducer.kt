package com.picke.presentation.ui.my.philosophertype

import com.picke.presentation.ui.my.philosophertype.model.PhilosopherTypeLoadState
import com.picke.presentation.ui.my.philosophertype.model.PhilosopherTypeMutation
import com.picke.presentation.ui.my.philosophertype.model.PhilosopherTypeUiState

internal fun reduce(
    state: PhilosopherTypeUiState,
    mutation: PhilosopherTypeMutation
): PhilosopherTypeUiState =
    when (mutation) {
        is PhilosopherTypeMutation.PhilosopherTypeLoaded -> {
            val philosopherType = mutation.philosopherType
            val loadState = if (philosopherType == null) {
                PhilosopherTypeLoadState.Locked
            } else {
                PhilosopherTypeLoadState.Loaded(philosopherType)
            }
            state.copy(loadState = loadState)
        }

        PhilosopherTypeMutation.PhilosopherTypeLoadFailed -> state.copy(loadState = PhilosopherTypeLoadState.LoadFailed)
    }