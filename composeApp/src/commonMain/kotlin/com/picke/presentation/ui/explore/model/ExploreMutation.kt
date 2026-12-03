package com.picke.presentation.ui.explore.model

internal sealed interface ExploreMutation {

    data class AlarmStatusLoaded(val hasNewNotice: Boolean) : ExploreMutation

    data object BattlesLoaded : ExploreMutation
}