package com.picke.presentation.ui.scenario

import com.picke.presentation.ui.scenario.model.ScenarioChoiceUiModel
import com.picke.presentation.ui.scenario.model.ScenarioMutation
import com.picke.presentation.ui.scenario.model.ScenarioOptionUiModel
import com.picke.presentation.ui.scenario.model.ScenarioUiAction
import com.picke.presentation.ui.scenario.model.ScenarioUiState

internal fun reduce(
    state: ScenarioUiState,
    action: ScenarioUiAction
): ScenarioUiState = when (action) {
    is ScenarioUiAction.SideEffectOnly -> state

    is ScenarioUiAction.OptionConfirm -> {
        when {
            !state.isOptionConfirmEnabled -> state

            state.isMidVoteEnabled -> state.copy(isRequesting = true)

            else -> state.withChoice(action.option)
        }
    }

    ScenarioUiAction.FinalVoteClick -> state.copy(isRequesting = state.isRequesting || state.isClassBattle)

    ScenarioUiAction.SpeedClick -> state.copy(playbackSpeed = state.nextPlaybackSpeed)

    ScenarioUiAction.ReviewConfirm -> {
        state.copy(
            pastScripts = emptyList(),
            scripts = state.pastScripts + state.scripts,
            isFinalVoteDialogVisible = false
        )
    }

    ScenarioUiAction.FinalVoteConfirm -> {
        state.copy(
            isRequesting = state.isRequesting || state.isClassBattle,
            isFinalVoteDialogVisible = false
        )
    }

    ScenarioUiAction.FinalVoteDialogDismiss -> state.copy(isFinalVoteDialogVisible = false)
}

internal fun reduce(
    state: ScenarioUiState,
    mutation: ScenarioMutation
): ScenarioUiState {
    val reduced = when (mutation) {
        ScenarioMutation.RequestFailed -> state

        is ScenarioMutation.ScenarioLoaded -> {
            state.copy(
                isMidVoteEnabled = mutation.isMidVoteEnabled,
                isLoading = false,
                title = mutation.title
            )
        }

        ScenarioMutation.ScenarioLoadFailed -> state.copy(isLoading = false, title = null)

        is ScenarioMutation.MidVoteSubmitted -> state.withChoice(mutation.option)

        is ScenarioMutation.NodeStarted -> {
            val isNodeChanged = state.scripts.isNotEmpty() && state.currentNodeId != mutation.nodeId
            val pastScripts =
                if (isNodeChanged) state.pastScripts + state.scripts else state.pastScripts
            state.copy(
                pastScripts = pastScripts,
                scripts = mutation.scripts,
                interactiveOptions = emptyList(),
                currentNodeId = mutation.nodeId,
                nodeEndTimeMs = mutation.nodeEndTimeMs
            )
        }

        is ScenarioMutation.OptionsShown -> state.copy(interactiveOptions = mutation.options)

        ScenarioMutation.ScenarioFinished -> {
            state.copy(isFinished = true, isFinalVoteDialogVisible = true)
        }

        is ScenarioMutation.PlayingChanged -> state.copy(isPlaying = mutation.isPlaying)

        is ScenarioMutation.PlaybackErrorChanged -> state.copy(isAudioErrorVisible = mutation.hasError)

        is ScenarioMutation.PlaybackSynced -> {
            state.copy(
                currentPositionMs = mutation.positionMs,
                maxListenedPositionMs = maxOf(state.maxListenedPositionMs, mutation.positionMs),
                totalDurationMs = mutation.totalDurationMs
            )
        }
    }
    return if (mutation is ScenarioMutation.RequestFinished) reduced.copy(isRequesting = false) else reduced
}

private fun ScenarioUiState.withChoice(option: ScenarioOptionUiModel): ScenarioUiState {
    val pastChoice = ScenarioChoiceUiModel(
        scriptIndex = pastScripts.size + scripts.lastIndex,
        options = interactiveOptions,
        selectedOptionId = option.optionId
    )
    return copy(
        pastChoices = pastChoices + pastChoice,
        interactiveOptions = emptyList()
    )
}