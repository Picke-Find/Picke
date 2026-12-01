package com.picke.presentation.ui.battleentry.model

sealed interface BattleRoutingUiEvent {

    data object NavigateBack : BattleRoutingUiEvent

    data class NavigateToPreVote(val battleId: Long) : BattleRoutingUiEvent

    data class NavigateToPerspective(val battleId: Long) : BattleRoutingUiEvent
}