package com.picke.presentation.ui.my.battleproposal.model

sealed interface BattleProposalUiEvent {

    data object NavigateBack : BattleProposalUiEvent

    data object NavigateToExplore : BattleProposalUiEvent

    data object ShowSubmittedToast : BattleProposalUiEvent

    data object ShowActionFailedToast : BattleProposalUiEvent
}