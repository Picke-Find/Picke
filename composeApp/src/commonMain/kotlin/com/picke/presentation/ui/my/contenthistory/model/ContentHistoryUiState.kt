package com.picke.presentation.ui.my.contenthistory.model

data class ContentHistoryUiState(
    val isRefreshing: Boolean = false,
    val selectedTab: ContentHistoryTab = ContentHistoryTab.COMMENT
)