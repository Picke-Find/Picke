package com.picke.presentation.ui.perspective.model

data class PerspectiveUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isRequesting: Boolean = false,
    val battle: PerspectiveBattleUiModel? = null,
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
}