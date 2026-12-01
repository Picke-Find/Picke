package com.picke.presentation.ui.perspective.model

data class PerspectiveListUiModel(
    val perspectives: List<PerspectiveUiModel> = emptyList(),
    val nextCursor: String? = null,
    val hasNext: Boolean = false,
    val isLoading: Boolean = false
) {
    internal val isFirstFetchNeeded: Boolean
        get() = perspectives.isEmpty() && hasNext

    internal val isNextFetchEnabled: Boolean
        get() = hasNext && !isLoading
}