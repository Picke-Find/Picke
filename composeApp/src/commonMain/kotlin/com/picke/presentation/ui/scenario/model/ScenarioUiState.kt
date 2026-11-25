package com.picke.presentation.ui.scenario.model

data class ScenarioUiState(
    val isLoading: Boolean = false,
    val nodeEndTimeMs: Long = 0L,
    val isPlaying: Boolean = false,
    val currentPositionMs: Long = 0L,
    val maxListenedPositionMs: Long = 0L,
    val totalDurationMs: Long = 0L,
    val playbackSpeed: Float = 1.0f,
    val interactiveOptions: List<ScenarioOptionUiModel> = emptyList(),
    val currentNodeId: String = "",
    val showOptions: Boolean = false,
    val showFinalVoteDialog: Boolean = false,
    val showAudioError: Boolean = false
) {
    val isForwardEnabled: Boolean
        get() = !showOptions && !showFinalVoteDialog && !showAudioError
}