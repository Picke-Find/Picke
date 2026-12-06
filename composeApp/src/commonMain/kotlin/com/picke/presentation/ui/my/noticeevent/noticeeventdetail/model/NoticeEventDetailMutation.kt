package com.picke.presentation.ui.my.noticeevent.noticeeventdetail.model

internal sealed interface NoticeEventDetailMutation {

    data class DetailLoaded(val detail: NoticeEventDetailUiModel) : NoticeEventDetailMutation

    data object DetailLoadFailed : NoticeEventDetailMutation
}