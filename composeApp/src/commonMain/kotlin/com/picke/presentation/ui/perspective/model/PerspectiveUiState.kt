package com.picke.presentation.ui.perspective.model

data class PerspectiveUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isRequesting: Boolean = false,
    val battleTitle: String = "",
    val opinionChanged: Boolean = false,
    val voteOptions: List<PerspectiveVoteOptionUiModel>? = null,
    val myPerspective: PerspectiveUiModel? = null,
    val lists: Map<Long?, PerspectiveListUiModel> = emptyMap(),
    val selectedOptionId: Long? = null,
    val sort: PerspectiveSort = PerspectiveSort.POPULAR,
    val editingPerspectiveId: Long? = null,
    val deletingPerspectiveId: Long? = null
) {
    val selectedList: PerspectiveListUiModel
        get() = lists[selectedOptionId] ?: PerspectiveListUiModel()

    val myReviewingPerspective: PerspectiveUiModel?
        get() = myPerspective?.takeIf { it.status != PerspectiveStatus.PUBLISHED }

    internal val isRefreshEnabled: Boolean
        get() = !isLoading && !isRefreshing

    internal val isDeleteEnabled: Boolean
        get() = deletingPerspectiveId != null && !isRequesting

    internal fun isSubmitEnabled(content: String): Boolean =
        content.isNotBlank() && !isLoading && !isRequesting

    internal fun listOrSeed(optionId: Long?): PerspectiveListUiModel {
        val list = lists[optionId]
        if (list != null) return list

        val allList = lists[null]
        val seed = PerspectiveListUiModel(
            perspectives = allList?.perspectives?.filter { it.optionId == optionId } ?: emptyList(),
            hasNext = allList?.hasNext ?: true
        )
        return seed.copy(isLoading = seed.isFirstFetchNeeded)
    }
}