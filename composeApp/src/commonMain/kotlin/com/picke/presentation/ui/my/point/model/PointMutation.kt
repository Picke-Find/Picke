package com.picke.presentation.ui.my.point.model

internal sealed interface PointMutation {

    data object HistoriesLoaded : PointMutation
}