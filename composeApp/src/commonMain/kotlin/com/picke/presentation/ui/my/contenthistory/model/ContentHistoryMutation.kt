package com.picke.presentation.ui.my.contenthistory.model

internal sealed interface ContentHistoryMutation {

    data object HistoriesLoaded : ContentHistoryMutation
}