package com.picke.presentation.ui.my.content.model

data class ContentHistoryUiState(
    val isRefreshing: Boolean = false,
    val selectedTab: ContentHistoryTab = ContentHistoryTab.COMMENT
)