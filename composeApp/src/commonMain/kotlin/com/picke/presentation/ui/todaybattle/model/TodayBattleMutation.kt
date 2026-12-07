package com.picke.presentation.ui.todaybattle.model

internal sealed interface TodayBattleMutation {

    data class TodayBattlesLoaded(val todayBattles: List<TodayBattleUiModel>) : TodayBattleMutation

    data object TodayBattlesLoadFailed : TodayBattleMutation
}