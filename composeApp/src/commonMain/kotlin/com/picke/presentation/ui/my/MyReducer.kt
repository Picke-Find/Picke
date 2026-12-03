package com.picke.presentation.ui.my

import com.picke.presentation.ui.my.model.MyMutation
import com.picke.presentation.ui.my.model.MyUiState

internal fun reduce(state: MyUiState, mutation: MyMutation): MyUiState = when (mutation) {
    is MyMutation.MyPageLoaded -> state.copy(isLoading = false, myPage = mutation.myPage)

    MyMutation.MyPageLoadFailed -> state.copy(isLoading = false, myPage = null)

    is MyMutation.AlarmStatusLoaded -> state.copy(hasNewNotice = mutation.hasNewNotice)
}