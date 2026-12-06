package com.picke.presentation.ui.my.noticeevent.noticeeventdetail.model

import com.picke.presentation.ui.my.noticeevent.model.NoticeEventTab

sealed interface NoticeEventDetailUiAction {

    data object BackClick : NoticeEventDetailUiAction

    data class TabSelect(val tab: NoticeEventTab) : NoticeEventDetailUiAction

    data object ListClick : NoticeEventDetailUiAction
}