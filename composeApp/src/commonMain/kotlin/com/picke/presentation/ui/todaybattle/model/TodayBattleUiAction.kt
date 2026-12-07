package com.picke.presentation.ui.todaybattle.model

sealed interface TodayBattleUiAction {

    data object BackClick : TodayBattleUiAction
}