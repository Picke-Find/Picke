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
            share = state.share.copy(isDialogVisible = true),
            isShareCaptureRequested = state.isShareContentFetchNeeded
        )
    }

    is PhilosopherTypeUiAction.ShareChannelClick -> {
        state.copy(share = state.share.copy(isDialogVisible = false))
    }

    PhilosopherTypeUiAction.ShareDismiss -> {
        state.copy(share = state.share.copy(isDialogVisible = false))
    }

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
            val share = state.share.copy(
                shareUrl = mutation.shareUrl,
                kakaoShareContent = mutation.kakaoShareContent
            )
            state.copy(share = share)
        }
    }
    val isRequestFinished = mutation is PhilosopherTypeMutation.RequestFinished
    return if (isRequestFinished) reduced.copy(isRequesting = false) else reduced
}