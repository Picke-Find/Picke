package com.picke.presentation.ui.scenario.model

sealed interface ScenarioUiEvent {

    data object NavigateBack : ScenarioUiEvent

    data class NavigateToNextStep(val battleId: Long) : ScenarioUiEvent

    data class NavigateToClassPostVote(val classId: Long) : ScenarioUiEvent

    data object ShowLoadFailedToast : ScenarioUiEvent

    data object ShowActionFailedToast : ScenarioUiEvent
}