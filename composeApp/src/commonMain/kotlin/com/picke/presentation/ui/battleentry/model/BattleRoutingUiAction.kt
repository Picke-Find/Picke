package com.picke.presentation.ui.battleentry.model

sealed interface BattleRoutingUiAction {

    data object BackClick : BattleRoutingUiAction
}