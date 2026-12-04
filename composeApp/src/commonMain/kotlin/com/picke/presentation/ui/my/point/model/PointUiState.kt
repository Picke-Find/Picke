package com.picke.presentation.ui.my.point.model

data class PointUiState(
    val isRefreshing: Boolean = false
) {
    internal val isRefreshEnabled: Boolean
        get() = !isRefreshing
}