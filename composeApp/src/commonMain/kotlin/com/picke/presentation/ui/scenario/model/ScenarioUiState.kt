package com.picke.presentation.ui.scenario.model

import com.picke.presentation.ui.component.AudioPlayerDefaults.PLAYBACK_SPEEDS

data class ScenarioUiState(
    val isClassBattle: Boolean = false,
    val isMidVoteEnabled: Boolean = false,
    val isLoading: Boolean = true,
    val isRequesting: Boolean = false,
    val title: String? = null,
    val pastScripts: List<ScenarioScriptUiModel> = emptyList(),
    val pastChoices: List<ScenarioChoiceUiModel> = emptyList(),
    val scripts: List<ScenarioScriptUiModel> = emptyList(),
    val interactiveOptions: List<ScenarioOptionUiModel> = emptyList(),
    val currentNodeId: String = "",
    val nodeEndTimeMs: Long = 0L,
    val isPlaying: Boolean = false,
    val currentPositionMs: Long = 0L,
    val maxListenedPositionMs: Long = 0L,
    val totalDurationMs: Long = 0L,
    val playbackSpeed: Float = 1.0f,
    val isAudioErrorVisible: Boolean = false,
    val isFinished: Boolean = false,
    val isFinalVoteDialogVisible: Boolean = false
) {
    val activeScriptIndex: Int
        get() = scripts.indexOfLast { it.startTimeMs <= currentPositionMs }

    val activePastScriptIndex: Int
        get() = if (activeScriptIndex < 0) {
            pastScripts.indexOfLast { it.startTimeMs <= currentPositionMs }
        } else {
            -1
        }

    val lastRevealedScriptIndex: Int
        get() = scripts.indexOfLast { it.startTimeMs <= maxListenedPositionMs }

    val isNodeEnded: Boolean
        get() = currentNodeId.isNotEmpty() && currentPositionMs >= nodeEndTimeMs

    val isOptionSelectorVisible: Boolean
        get() = isNodeEnded && interactiveOptions.isNotEmpty()

    val isOptionConfirmEnabled: Boolean
        get() = isOptionSelectorVisible && !isRequesting

    val isForwardEnabled: Boolean
        get() = !isNodeEnded && !isAudioErrorVisible && !isFinalVoteDialogVisible

    internal val nextPlaybackSpeed: Float
        get() {
            val nextIndex = (PLAYBACK_SPEEDS.indexOf(playbackSpeed) + 1).mod(PLAYBACK_SPEEDS.size)
            return PLAYBACK_SPEEDS[nextIndex]
        }
}