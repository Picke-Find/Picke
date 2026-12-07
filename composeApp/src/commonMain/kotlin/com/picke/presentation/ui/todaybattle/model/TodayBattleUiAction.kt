package com.picke.presentation.ui.todaybattle.model

sealed interface TodayBattleUiAction {

    sealed interface StateOnly : TodayBattleUiAction

    sealed interface SideEffectOnly : TodayBattleUiAction

    data object BackClick : SideEffectOnly

    data class OptionSelect(val optionId: Long) : StateOnly

    data object EnterClick : TodayBattleUiAction
}