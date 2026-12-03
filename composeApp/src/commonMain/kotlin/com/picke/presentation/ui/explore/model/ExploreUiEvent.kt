package com.picke.presentation.ui.explore.model

sealed interface ExploreUiEvent {

    data class NavigateToBattle(val battleId: Long) : ExploreUiEvent
}