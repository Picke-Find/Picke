package com.picke.presentation.ui.my.battleproposal.model

internal sealed interface BattleProposalMutation {

    sealed interface RequestFinished : BattleProposalMutation

    data object RequestFailed : RequestFinished

    data object Submitted : RequestFinished

    data object PointShortage : RequestFinished
}