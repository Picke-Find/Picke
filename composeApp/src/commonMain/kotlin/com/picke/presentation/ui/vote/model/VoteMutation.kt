package com.picke.presentation.ui.vote.model

internal sealed interface VoteMutation {

    sealed interface RequestFinished : VoteMutation

    data object RequestFailed : RequestFinished

    data class BattleDetailLoaded(val battleDetail: BattleDetailUiModel) : VoteMutation

    data object BattleDetailLoadFailed : VoteMutation

    data object PointShortage : RequestFinished
}