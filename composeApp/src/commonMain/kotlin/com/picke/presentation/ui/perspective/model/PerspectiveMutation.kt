package com.picke.presentation.ui.perspective.model

internal sealed interface PerspectiveMutation {

    sealed interface RequestFinished : PerspectiveMutation

    data object RequestFailed : RequestFinished

    data class PerspectivesLoaded(
        val battleTitle: String,
        val opinionChanged: Boolean,
        val voteOptions: List<PerspectiveVoteOptionUiModel>,
        val myPerspective: PerspectiveUiModel?,
        val optionId: Long?,
        val sort: PerspectiveSort,
        val page: PerspectivePageUiModel
    ) : PerspectiveMutation

    data object PerspectivesLoadFailed : PerspectiveMutation

    data class PerspectivePageLoaded(
        val optionId: Long?,
        val sort: PerspectiveSort,
        val page: PerspectivePageUiModel
    ) : PerspectiveMutation

    data class PerspectivePageLoadFailed(
        val optionId: Long?,
        val sort: PerspectiveSort
    ) : PerspectiveMutation

    data object PerspectiveSubmitted : RequestFinished

    data class PerspectiveDeleted(val perspectiveId: Long) : RequestFinished
}