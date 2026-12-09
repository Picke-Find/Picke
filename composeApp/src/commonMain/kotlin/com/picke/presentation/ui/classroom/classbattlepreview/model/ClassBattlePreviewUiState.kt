package com.picke.presentation.ui.classroom.classbattlepreview.model

import com.picke.presentation.ui.component.AudioPlayerDefaults.PLAYBACK_SPEEDS
import com.picke.presentation.ui.scenario.model.ScenarioScriptUiModel

data class ClassBattlePreviewUiState(
    val isLoading: Boolean = true,
    val title: String? = null,
    val scripts: List<ScenarioScriptUiModel> = emptyList(),
    val visibleScripts: List<ScenarioScriptUiModel> = emptyList(),
    val isPlaying: Boolean = false,
    val currentPositionMs: Long = 0L,
    val totalDurationMs: Long = 0L,
    val playbackSpeed: Float = 1.0f
) {
    val activeIndex: Int
        get() = scripts.indexOfLast { it.startTimeMs <= currentPositionMs }

    internal val isPreviewEnded: Boolean
        get() = currentPositionMs >= totalDurationMs

    internal val nextPlaybackSpeed: Float
        get() {
            val nextIndex = (PLAYBACK_SPEEDS.indexOf(playbackSpeed) + 1).mod(PLAYBACK_SPEEDS.size)
            return PLAYBACK_SPEEDS[nextIndex]
        }
}