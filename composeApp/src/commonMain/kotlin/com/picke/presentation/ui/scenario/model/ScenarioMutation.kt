package com.picke.presentation.ui.scenario.model

internal sealed interface ScenarioMutation {

    sealed interface RequestFinished : ScenarioMutation

    data object RequestFailed : RequestFinished

    data class MidVoteSubmitted(val option: ScenarioOptionUiModel) : RequestFinished

    data class ScenarioLoaded(
        val title: String,
        val isMidVoteEnabled: Boolean
    ) : ScenarioMutation

    data object ScenarioLoadFailed : ScenarioMutation

    data class NodeStarted(
        val nodeId: String,
        val scripts: List<ScenarioScriptUiModel>,
        val nodeEndTimeMs: Long
    ) : ScenarioMutation

    data class OptionsShown(val options: List<ScenarioOptionUiModel>) : ScenarioMutation

    data object ScenarioFinished : ScenarioMutation

    data class PlayingChanged(val isPlaying: Boolean) : ScenarioMutation

    data class PlaybackErrorChanged(val hasError: Boolean) : ScenarioMutation

    data class PlaybackSynced(
        val positionMs: Long,
        val totalDurationMs: Long
    ) : ScenarioMutation
}