package com.picke.presentation.ui.my.noticeevent.noticeeventdetail

import com.picke.presentation.ui.my.noticeevent.noticeeventdetail.model.NoticeEventDetailMutation
import com.picke.presentation.ui.my.noticeevent.noticeeventdetail.model.NoticeEventDetailUiState

internal fun reduce(
    state: NoticeEventDetailUiState,
    mutation: NoticeEventDetailMutation
): NoticeEventDetailUiState = when (mutation) {
    is NoticeEventDetailMutation.DetailLoaded -> {
        state.copy(isLoading = false, detail = mutation.detail)
    }

    NoticeEventDetailMutation.DetailLoadFailed -> state.copy(isLoading = false)
}