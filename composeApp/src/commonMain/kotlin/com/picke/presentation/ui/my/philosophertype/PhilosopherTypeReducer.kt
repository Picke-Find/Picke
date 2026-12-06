package com.picke.presentation.ui.my.philosophertype

import com.picke.presentation.ui.my.philosophertype.model.PhilosopherTypeLoadState
import com.picke.presentation.ui.my.philosophertype.model.PhilosopherTypeMutation
import com.picke.presentation.ui.my.philosophertype.model.PhilosopherTypeUiAction
import com.picke.presentation.ui.my.philosophertype.model.PhilosopherTypeUiState

internal fun reduce(
    state: PhilosopherTypeUiState,
    action: PhilosopherTypeUiAction
): PhilosopherTypeUiState = when (action) {
    is PhilosopherTypeUiAction.SideEffectOnly -> state

    PhilosopherTypeUiAction.ShareClick -> {
        state.copy(
            isRequesting = state.isRequesting || state.isShareContentFetchNeeded,
            isShareDialogVisible = true,
            isShareCaptureRequested = state.isShareContentFetchNeeded
        )
    }

    is PhilosopherTypeUiAction.ShareChannelClick -> state.copy(isShareDialogVisible = false)

    PhilosopherTypeUiAction.ShareDismiss -> state.copy(isShareDialogVisible = false)

    is PhilosopherTypeUiAction.ShareCaptureReceive -> {
        state.copy(isShareCaptureRequested = false, shareImage = action.image)
    }
}

internal fun reduce(
    state: PhilosopherTypeUiState,
    mutation: PhilosopherTypeMutation
): PhilosopherTypeUiState {
    val reduced = when (mutation) {
        PhilosopherTypeMutation.RequestFailed -> state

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

        is PhilosopherTypeMutation.ShareContentLoaded -> {
            state.copy(shareUrl = mutation.shareUrl, kakaoShareContent = mutation.kakaoShareContent)
        }
    }
    val isRequestFinished = mutation is PhilosopherTypeMutation.RequestFinished
    return if (isRequestFinished) reduced.copy(isRequesting = false) else reduced
}