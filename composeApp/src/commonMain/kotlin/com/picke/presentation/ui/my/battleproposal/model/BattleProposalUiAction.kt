package com.picke.presentation.ui.my.battleproposal.model

sealed interface BattleProposalUiAction {

    sealed interface StateOnly : BattleProposalUiAction

    sealed interface SideEffectOnly : BattleProposalUiAction

    data object BackClick : SideEffectOnly

    data class CategoryClick(val category: BattleProposalCategory) : StateOnly

    data class TopicChange(val topic: String) : StateOnly

    data class SubmitClick(val description: String) : BattleProposalUiAction

    data object PointShortageConfirm : BattleProposalUiAction

    data object PointShortageDismiss : StateOnly
}