package com.picke.presentation.ui.explore.model

sealed interface ExploreUiAction {

    sealed interface StateOnly : ExploreUiAction

    sealed interface SideEffectOnly : ExploreUiAction

    data object AlarmClick : SideEffectOnly

    data class CategorySelect(val category: ExploreCategory) : StateOnly

    data class SortSelect(val sort: ExploreSort) : StateOnly

    data object Refresh : ExploreUiAction

    data class BattleClick(val battleId: Long) : SideEffectOnly
}