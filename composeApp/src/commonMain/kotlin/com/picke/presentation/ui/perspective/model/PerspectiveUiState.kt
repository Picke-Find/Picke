package com.picke.presentation.ui.perspective.model

data class PerspectiveUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isListLoading: Boolean = false,
    val battleTitle: String = "",
    val opinionChanged: Boolean = false,
    val voteOptions: List<PerspectiveVoteOptionUiModel>? = null,
    val myPerspective: PerspectiveUiModel? = null,
    val perspectives: List<PerspectiveUiModel> = emptyList(),
    val nextCursor: String? = null,
    val hasNext: Boolean = false,
    val sort: PerspectiveSort = PerspectiveSort.POPULAR
) {
    val myReviewingPerspective: PerspectiveUiModel?
        get() = myPerspective?.takeIf { it.status != PerspectiveStatus.PUBLISHED }

    internal val isRefreshEnabled: Boolean
        get() = !isLoading && !isRefreshing

    internal val isNextFetchEnabled: Boolean
        get() = hasNext && !isListLoading && !isRefreshing
}