package com.picke.presentation.ui.todaybattle.model

import com.picke.presentation.share.ShareUiState

data class TodayBattleUiState(
    val isLoading: Boolean = true,
    val isRequesting: Boolean = false,
    val todayBattles: List<TodayBattleUiModel>? = null,
    val selectedOptionId: Long? = null,
    val share: ShareUiState = ShareUiState(),
    val isInstagramCaptureRequested: Boolean = false
) {
    val isEnterEnabled: Boolean
        get() = selectedOptionId != null && !isRequesting

    internal val isShareLinkFetchNeeded: Boolean
        get() = share.shareUrl == null && !isRequesting
}