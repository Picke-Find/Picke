package com.picke.presentation.ui.my.noticeevent.noticeeventdetail.model

import com.picke.presentation.ui.my.noticeevent.model.NoticeEventTab

data class NoticeEventDetailUiState(
    val selectedTab: NoticeEventTab,
    val isLoading: Boolean = true,
    val detail: NoticeEventDetailUiModel? = null
)