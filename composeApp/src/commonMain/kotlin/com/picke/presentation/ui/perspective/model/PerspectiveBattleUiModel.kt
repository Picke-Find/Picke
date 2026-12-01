package com.picke.presentation.ui.perspective.model

data class PerspectiveBattleUiModel(
    val battleTitle: String,
    val opinionChanged: Boolean,
    val voteOptions: List<PerspectiveVoteOptionUiModel>
)