package com.picke.presentation.ui.todaybattle.model

sealed interface TodayBattleUiEvent {

    data object NavigateBack : TodayBattleUiEvent

    data class NavigateToScenario(val battleId: Long) : TodayBattleUiEvent

    data class NavigateToBattle(val battleId: Long) : TodayBattleUiEvent

    data object ShowLoadFailedToast : TodayBattleUiEvent

    data object ShowActionFailedToast : TodayBattleUiEvent

    data object ShowLinkCopiedToast : TodayBattleUiEvent
}