package com.picke.presentation.ui.sharedphilosophertype

import com.picke.presentation.ui.sharedphilosophertype.model.SharedPhilosopherTypeMutation
import com.picke.presentation.ui.sharedphilosophertype.model.SharedPhilosopherTypeUiState

internal fun reduce(
    state: SharedPhilosopherTypeUiState,
    mutation: SharedPhilosopherTypeMutation
): SharedPhilosopherTypeUiState = when (mutation) {
    is SharedPhilosopherTypeMutation.PhilosopherTypeLoaded -> {
        state.copy(isLoading = false, philosopherType = mutation.philosopherType)
    }

    SharedPhilosopherTypeMutation.PhilosopherTypeLoadFailed -> state.copy(isLoading = false)
}