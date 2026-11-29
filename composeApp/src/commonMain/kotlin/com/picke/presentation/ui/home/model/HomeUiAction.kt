package com.picke.presentation.ui.home.model

sealed interface HomeUiAction {

    sealed interface SideEffectOnly : HomeUiAction

    data object Refresh : HomeUiAction

    data class BattleClick(val battleId: Long) : SideEffectOnly
}