package com.picke.presentation.ui.vote.model

import com.picke.presentation.share.KakaoShareContent
import com.picke.presentation.ui.component.dialog.ShareChannel

data class VoteUiState(
    val voteType: VoteType,
    val isLoading: Boolean = true,
    val isRequesting: Boolean = false,
    val battleDetail: BattleDetailUiModel? = null,
    val selectedOptionId: Long? = null,
    val shareChannels: List<ShareChannel> = emptyList(),
    val shareUrl: String? = null,
    val kakaoShareContent: KakaoShareContent? = null,
    val isShareDialogVisible: Boolean = false,
    val isInstagramCaptureRequested: Boolean = false,
    val isPointShortageDialogVisible: Boolean = false
) {
    val isSubmitEnabled: Boolean
        get() = selectedOptionId != null && !isRequesting

    internal val isShareLinkFetchNeeded: Boolean
        get() = shareUrl == null && !isRequesting
}