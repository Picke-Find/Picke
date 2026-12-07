package com.picke.presentation.ui.todaybattle.model

data class TodayBattleUiState(
    val isLoading: Boolean = true,
    val isRequesting: Boolean = false,
    val todayBattles: List<TodayBattleUiModel>? = null,
    val selectedOptionId: Long? = null
) {
    val isEnterEnabled: Boolean
        get() = selectedOptionId != null && !isRequesting
}