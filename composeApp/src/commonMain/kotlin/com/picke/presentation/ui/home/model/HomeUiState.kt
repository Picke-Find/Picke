package com.picke.presentation.ui.home.model

data class HomeUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val hasNewNotice: Boolean = false,
    val editorPicks: List<HomeEditorPickUiModel>? = null,
    val trendingBattles: List<HomeTrendingBattleUiModel> = emptyList(),
    val bestBattles: List<HomeBestBattleUiModel> = emptyList(),
    val bestComments: List<HomeBestCommentUiModel> = emptyList(),
    val newBattles: List<HomeNewBattleUiModel> = emptyList(),
    val attendance: AttendanceUiModel? = null
) {
    val isContentEmpty: Boolean
        get() = editorPicks.isNullOrEmpty() &&
                trendingBattles.isEmpty() &&
                bestBattles.isEmpty() &&
                bestComments.isEmpty() &&
                newBattles.isEmpty()
}