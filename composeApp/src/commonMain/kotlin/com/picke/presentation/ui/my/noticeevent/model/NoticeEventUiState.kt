package com.picke.presentation.ui.my.noticeevent.model

data class NoticeEventUiState(
    val isRefreshing: Boolean = false,
    val selectedTab: NoticeEventTab = NoticeEventTab.NOTICE
)