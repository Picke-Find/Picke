package com.picke.presentation.ui.my

import com.picke.presentation.ui.my.model.MyMutation
import com.picke.presentation.ui.my.model.MyUiAction
import com.picke.presentation.ui.my.model.MyUiState

internal fun reduce(state: MyUiState, action: MyUiAction): MyUiState = when (action) {
    is MyUiAction.SideEffectOnly -> state

    MyUiAction.Refresh -> if (state.isRefreshing) state else state.copy(isRefreshing = true)
}

internal fun reduce(state: MyUiState, mutation: MyMutation): MyUiState = when (mutation) {
    is MyMutation.MyPageLoaded -> {
        state.copy(
            isLoading = false,
            isRefreshing = false,
            myPage = mutation.myPage
        )
    }

    MyMutation.MyPageLoadFailed -> state.copy(isLoading = false, isRefreshing = false)

    is MyMutation.AlarmStatusLoaded -> state.copy(hasNewNotice = mutation.hasNewNotice)
}