package com.picke.presentation.ui.vote.model

import com.picke.presentation.share.KakaoShareContent

internal sealed interface VoteMutation {

    sealed interface RequestFinished : VoteMutation

    data object RequestFailed : RequestFinished

    data class BattleDetailLoaded(val battleDetail: BattleDetailUiModel) : VoteMutation

    data object BattleDetailLoadFailed : VoteMutation

    data class ShareLinkLoaded(
        val shareUrl: String,
        val kakaoShareContent: KakaoShareContent?
    ) : RequestFinished

    data object PointShortage : RequestFinished
}