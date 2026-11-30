package com.picke.presentation.ui.scenario.model

sealed interface ScenarioUiEvent {

    data object NavigateBack : ScenarioUiEvent

    data class NavigateToNextStep(val battleId: Long) : ScenarioUiEvent

    data object ShowLoadFailedToast : ScenarioUiEvent
}