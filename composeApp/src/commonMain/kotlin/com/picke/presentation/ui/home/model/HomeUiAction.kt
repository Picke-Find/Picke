package com.picke.presentation.ui.home.model

sealed interface HomeUiAction {

    sealed interface StateOnly : HomeUiAction

    sealed interface SideEffectOnly : HomeUiAction

    data object AlarmClick : SideEffectOnly

    data object Refresh : HomeUiAction

    data class BattleClick(val battleId: Long) : SideEffectOnly

    data object AttendanceSheetDismiss : StateOnly
}