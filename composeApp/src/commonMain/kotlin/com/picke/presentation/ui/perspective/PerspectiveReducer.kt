package com.picke.presentation.ui.perspective

import com.picke.presentation.ui.perspective.model.PerspectiveDialog
import com.picke.presentation.ui.perspective.model.PerspectiveMutation
import com.picke.presentation.ui.perspective.model.PerspectiveUiAction
import com.picke.presentation.ui.perspective.model.PerspectiveUiState

internal fun reduce(state: PerspectiveUiState, action: PerspectiveUiAction): PerspectiveUiState =
    when (action) {
        is PerspectiveUiAction.SideEffectOnly -> state

        is PerspectiveUiAction.OptionTabSelect -> state.copy(selectedOptionId = action.optionId)

        is PerspectiveUiAction.SortSelect -> state.copy(sort = action.sort)

        PerspectiveUiAction.Refresh -> {
            if (state.isRefreshEnabled) state.copy(isRefreshing = true) else state
        }

        is PerspectiveUiAction.LikeClick -> {
            if (!action.isMine && state.isLikeEnabled) state.copy(isRequesting = true) else state
        }

        is PerspectiveUiAction.EditClick -> state.copy(editingPerspectiveId = action.perspectiveId)

        is PerspectiveUiAction.DeleteClick -> state.copy(dialog = PerspectiveDialog.Delete(action.perspectiveId))

        is PerspectiveUiAction.ReportClick -> {
            state.copy(dialog = PerspectiveDialog.Report(action.perspectiveId))
        }

        is PerspectiveUiAction.SubmitClick -> {
            if (state.isSubmitEnabled(action.content)) state.copy(isRequesting = true) else state
        }

        PerspectiveUiAction.DeleteConfirm -> {
            state.copy(isRequesting = state.isRequesting || state.isDeleteEnabled, dialog = null)
        }

        PerspectiveUiAction.ReportConfirm -> {
            state.copy(
                isRequesting = state.isRequesting || state.isReportEnabled,
                dialog = null
            )
        }

        is PerspectiveUiAction.SubmitRetryConfirm -> {
            state.copy(
                isRequesting = state.isRequesting || state.isSubmitEnabled(action.content),
                dialog = null
            )
        }

        PerspectiveUiAction.DialogDismiss -> state.copy(dialog = null)
    }

internal fun reduce(state: PerspectiveUiState, mutation: PerspectiveMutation): PerspectiveUiState {
    val reduced = when (mutation) {
        PerspectiveMutation.RequestFailed -> state

        is PerspectiveMutation.BattleLoaded -> {
            state.copy(
                isLoading = false,
                isRefreshing = false,
                battle = mutation.battle,
                isOptionImageVisible = mutation.isOptionImageVisible,
                myPerspective = mutation.myPerspective
            )
        }

        PerspectiveMutation.BattleLoadFailed -> {
            state.copy(
                isLoading = false,
                isRefreshing = false
            )
        }

        is PerspectiveMutation.MyPerspectiveLoaded -> state.copy(myPerspective = mutation.myPerspective)

        PerspectiveMutation.PerspectiveLikeToggled -> state

        PerspectiveMutation.PerspectiveSubmitted -> state.copy(editingPerspectiveId = null)

        is PerspectiveMutation.PerspectiveSubmitFailed -> state.copy(dialog = mutation.dialog)

        is PerspectiveMutation.PerspectiveDeleted -> {
            val deletedId = mutation.perspectiveId
            state.copy(
                myPerspective = state.myPerspective?.takeIf { it.perspectiveId != deletedId },
                editingPerspectiveId = state.editingPerspectiveId?.takeIf { it != deletedId }
            )
        }

        PerspectiveMutation.PerspectiveReported -> state
    }
    return if (mutation is PerspectiveMutation.RequestFinished) reduced.copy(isRequesting = false) else reduced
}