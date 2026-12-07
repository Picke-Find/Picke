package com.picke.presentation.ui.todaybattle.model

internal sealed interface TodayBattleMutation {

    sealed interface RequestFinished : TodayBattleMutation

    data object RequestFailed : RequestFinished

    data class TodayBattlesLoaded(val todayBattles: List<TodayBattleUiModel>) : TodayBattleMutation

    data object TodayBattlesLoadFailed : TodayBattleMutation
}