package com.picke.presentation.ui.scenario.model

sealed interface ScenarioUiAction {

    sealed interface SideEffectOnly : ScenarioUiAction

    data object BackClick : SideEffectOnly

    data class ScriptClick(val startTimeMs: Long) : SideEffectOnly

    data class OptionConfirm(val option: ScenarioOptionUiModel) : ScenarioUiAction

    data class Seek(val ratio: Float) : SideEffectOnly

    data object SpeedClick : ScenarioUiAction

    data object RewindClick : SideEffectOnly

    data object PlayPauseClick : SideEffectOnly

    data object ForwardClick : SideEffectOnly

    data object ReplayClick : SideEffectOnly

    data object ScreenStop : SideEffectOnly
}