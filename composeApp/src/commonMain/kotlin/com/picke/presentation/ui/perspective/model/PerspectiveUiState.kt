package com.picke.presentation.ui.perspective.model

data class PerspectiveUiState(
    val isClassBattle: Boolean = false,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isRequesting: Boolean = false,
    val battle: PerspectiveBattleUiModel? = null,
    val classSetting: PerspectiveClassSettingUiModel? = null,
    val myPerspective: PerspectiveUiModel? = null,
    val selectedOptionId: Long? = null,
    val sort: PerspectiveSort = PerspectiveSort.POPULAR,
    val editingPerspectiveId: Long? = null,
    val dialog: PerspectiveDialog? = null
) {
    val myReviewingPerspective: PerspectiveUiModel?
        get() = myPerspective?.takeIf { it.status != PerspectiveStatus.PUBLISHED }

    internal val isRefreshEnabled: Boolean
        get() = !isLoading && !isRefreshing

    internal val isLikeEnabled: Boolean
        get() = !isRequesting

    internal val isDeleteEnabled: Boolean
        get() = dialog is PerspectiveDialog.Delete && !isRequesting

    internal val isReportEnabled: Boolean
        get() = dialog is PerspectiveDialog.Report && !isRequesting

    internal fun isSubmitEnabled(content: String): Boolean =
        content.isNotBlank() && !isLoading && !isRequesting
}