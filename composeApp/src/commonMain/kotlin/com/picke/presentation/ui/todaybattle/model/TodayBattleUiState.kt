package com.picke.presentation.ui.todaybattle.model

data class TodayBattleUiState(
    val isLoading: Boolean = true,
    val todayBattles: List<TodayBattleUiModel>? = null
)