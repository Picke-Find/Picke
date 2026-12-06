package com.picke.presentation.ui.my.noticeevent.model

data class NoticeEventUiState(
    val selectedTab: NoticeEventTab,
    val isRefreshing: Boolean = false
)