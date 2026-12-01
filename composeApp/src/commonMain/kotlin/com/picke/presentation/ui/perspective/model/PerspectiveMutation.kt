package com.picke.presentation.ui.perspective.model

internal sealed interface PerspectiveMutation {

    data class PerspectivesLoaded(
        val battleTitle: String,
        val opinionChanged: Boolean,
        val voteOptions: List<PerspectiveVoteOptionUiModel>,
        val myPerspective: PerspectiveUiModel?,
        val page: PerspectivePageUiModel
    ) : PerspectiveMutation

    data object PerspectivesLoadFailed : PerspectiveMutation

    data class NextPerspectivesLoaded(val page: PerspectivePageUiModel) : PerspectiveMutation

    data object NextPerspectivesLoadFailed : PerspectiveMutation
}