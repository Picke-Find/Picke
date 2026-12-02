package com.picke.presentation.ui.comment.model

import com.picke.presentation.ui.perspective.model.PerspectiveUiModel

data class CommentUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val perspective: PerspectiveUiModel? = null
) {
    internal val isRefreshEnabled: Boolean
        get() = !isLoading && !isRefreshing
}