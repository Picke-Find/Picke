package com.picke.presentation.ui.home.model

internal sealed interface HomeMutation {

    data class HomeLoaded(
        val editorPicks: List<HomeEditorPickUiModel>,
        val trendingBattles: List<HomeTrendingBattleUiModel>,
        val bestBattles: List<HomeBestBattleUiModel>,
        val bestComments: List<HomeBestCommentUiModel>,
        val newBattles: List<HomeNewBattleUiModel>
    ) : HomeMutation

    data object HomeLoadFailed : HomeMutation

    data class AlarmStatusLoaded(val hasNewNotice: Boolean) : HomeMutation

    data class AttendanceLoaded(val attendance: AttendanceUiModel) : HomeMutation
}