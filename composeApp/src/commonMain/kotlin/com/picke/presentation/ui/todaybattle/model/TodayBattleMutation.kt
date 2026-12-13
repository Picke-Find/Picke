package com.picke.presentation.ui.todaybattle.model

import com.picke.presentation.share.KakaoShareContent

internal sealed interface TodayBattleMutation {

    sealed interface RequestFinished : TodayBattleMutation

    data object RequestFailed : RequestFinished

    data class TodayBattlesLoaded(
        val todayBattles: List<TodayBattleUiModel>,
        val shareUrl: String?,
        val kakaoShareContent: KakaoShareContent?
    ) : TodayBattleMutation

    data object TodayBattlesLoadFailed : TodayBattleMutation
}