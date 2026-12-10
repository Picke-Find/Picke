package com.picke.presentation.ui.scenario.model

sealed interface ScenarioUiAction {

    sealed interface StateOnly : ScenarioUiAction

    sealed interface SideEffectOnly : ScenarioUiAction

    data object BackClick : SideEffectOnly

    data class ScriptClick(val startTimeMs: Long) : SideEffectOnly

    data class OptionConfirm(val option: ScenarioOptionUiModel) : ScenarioUiAction

    data object FinalVoteClick : ScenarioUiAction

    data class Seek(val ratio: Float) : SideEffectOnly

    data object SpeedClick : ScenarioUiAction

    data object RewindClick : SideEffectOnly

    data object PlayPauseClick : SideEffectOnly

    data object ForwardClick : SideEffectOnly

    data object ReplayClick : SideEffectOnly

    data object ReviewConfirm : ScenarioUiAction

    data object FinalVoteConfirm : ScenarioUiAction

    data object FinalVoteDialogDismiss : StateOnly

    data object ScreenStop : SideEffectOnly
}