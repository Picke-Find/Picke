package com.picke.presentation.ui.todaybattle

import com.picke.presentation.ui.component.dialog.ShareChannel
import com.picke.presentation.ui.todaybattle.model.TodayBattleMutation
import com.picke.presentation.ui.todaybattle.model.TodayBattleUiAction
import com.picke.presentation.ui.todaybattle.model.TodayBattleUiState

internal fun reduce(state: TodayBattleUiState, action: TodayBattleUiAction): TodayBattleUiState =
    when (action) {
        is TodayBattleUiAction.SideEffectOnly -> state

        TodayBattleUiAction.ShareClick -> {
            state.copy(
                isRequesting = state.isRequesting || state.isShareLinkFetchNeeded,
                share = state.share.copy(isDialogVisible = true)
            )
        }

        is TodayBattleUiAction.OptionSelect -> state.copy(selectedOptionId = action.optionId)

        TodayBattleUiAction.EnterClick -> if (state.isEnterEnabled) state.copy(isRequesting = true) else state

        is TodayBattleUiAction.ShareChannelClick -> {
            state.copy(
                share = state.share.copy(isDialogVisible = false),
                isInstagramCaptureRequested = action.channel == ShareChannel.INSTAGRAM
            )
        }

        TodayBattleUiAction.ShareDismiss -> state.copy(share = state.share.copy(isDialogVisible = false))

        is TodayBattleUiAction.InstagramCaptureReceive -> state.copy(isInstagramCaptureRequested = false)
    }

internal fun reduce(state: TodayBattleUiState, mutation: TodayBattleMutation): TodayBattleUiState {
    val reduced = when (mutation) {
        TodayBattleMutation.RequestFailed -> state

        is TodayBattleMutation.TodayBattlesLoaded -> {
            state.copy(isLoading = false, todayBattles = mutation.todayBattles)
        }

        TodayBattleMutation.TodayBattlesLoadFailed -> {
            state.copy(isLoading = false, todayBattles = null)
        }

        is TodayBattleMutation.ShareLinkLoaded -> {
            val share = state.share.copy(
                shareUrl = mutation.shareUrl,
                kakaoShareContent = mutation.kakaoShareContent
            )
            state.copy(share = share)
        }
    }
    return if (mutation is TodayBattleMutation.RequestFinished) reduced.copy(isRequesting = false) else reduced
}