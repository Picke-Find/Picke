package com.picke.presentation.ui.todaybattle.model

sealed interface TodayBattleUiEvent {

    data object NavigateBack : TodayBattleUiEvent

    data object ShowLoadFailedToast : TodayBattleUiEvent
}