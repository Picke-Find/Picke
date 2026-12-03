package com.picke.presentation.ui.explore.model

data class ExploreUiState(
    val isRefreshing: Boolean = false,
    val hasNewNotice: Boolean = false,
    val selectedCategory: ExploreCategory = ExploreCategory.ALL,
    val sort: ExploreSort = ExploreSort.POPULAR
) {
    internal val isRefreshEnabled: Boolean
        get() = !isRefreshing
}