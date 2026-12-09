package com.picke.presentation.ui.classroom.classbattlepreview

import com.picke.presentation.ui.classroom.classbattlepreview.model.ClassBattlePreviewMutation
import com.picke.presentation.ui.classroom.classbattlepreview.model.ClassBattlePreviewUiAction
import com.picke.presentation.ui.classroom.classbattlepreview.model.ClassBattlePreviewUiState

internal fun reduce(
    state: ClassBattlePreviewUiState,
    action: ClassBattlePreviewUiAction
): ClassBattlePreviewUiState =
    when (action) {
        is ClassBattlePreviewUiAction.SideEffectOnly -> state

        ClassBattlePreviewUiAction.SpeedClick -> state.copy(playbackSpeed = state.nextPlaybackSpeed)
    }

internal fun reduce(
    state: ClassBattlePreviewUiState,
    mutation: ClassBattlePreviewMutation
): ClassBattlePreviewUiState =
    when (mutation) {
        is ClassBattlePreviewMutation.BattlePreviewLoaded -> {
            state.copy(
                isLoading = false,
                title = mutation.title,
                scripts = mutation.scripts,
                totalDurationMs = mutation.totalDurationMs
            )
        }

        ClassBattlePreviewMutation.BattlePreviewLoadFailed -> state.copy(isLoading = false)

        is ClassBattlePreviewMutation.PlayingChanged -> state.copy(isPlaying = mutation.isPlaying)

        is ClassBattlePreviewMutation.PositionSynced -> {
            val revealedCount = state.scripts.count { it.startTimeMs <= mutation.positionMs }
            val visibleScripts = if (revealedCount > state.visibleScripts.size) {
                state.scripts.take(revealedCount)
            } else {
                state.visibleScripts
            }
            state.copy(
                visibleScripts = visibleScripts,
                currentPositionMs = mutation.positionMs
            )
        }
    }