package com.picke.presentation.ui.my.content.model

internal sealed interface ContentHistoryMutation {

    data object HistoriesLoaded : ContentHistoryMutation
}