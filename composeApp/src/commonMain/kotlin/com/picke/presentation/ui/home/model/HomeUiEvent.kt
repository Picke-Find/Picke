package com.picke.presentation.ui.home.model

sealed interface HomeUiEvent {

    data class NavigateToBattle(val battleId: Long) : HomeUiEvent

    data object ShowLoadFailedToast : HomeUiEvent
}