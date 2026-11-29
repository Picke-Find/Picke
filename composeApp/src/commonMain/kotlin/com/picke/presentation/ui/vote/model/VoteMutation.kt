package com.picke.presentation.ui.vote.model

internal sealed interface VoteMutation {

    data class BattleDetailLoaded(val battleDetail: BattleDetailUiModel) : VoteMutation

    data object BattleDetailLoadFailed : VoteMutation
}