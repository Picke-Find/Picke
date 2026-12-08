package com.picke.presentation.ui.classroom.classdetail

import com.picke.presentation.ui.classroom.classdetail.model.ClassDetailMutation
import com.picke.presentation.ui.classroom.classdetail.model.ClassDetailUiAction
import com.picke.presentation.ui.classroom.classdetail.model.ClassDetailUiState

internal fun reduce(state: ClassDetailUiState, action: ClassDetailUiAction): ClassDetailUiState =
    when (action) {
        is ClassDetailUiAction.SideEffectOnly -> state

        ClassDetailUiAction.MoreClick -> state.copy(isManageSheetVisible = true)

        ClassDetailUiAction.ManageDeleteClick -> {
            state.copy(isManageSheetVisible = false, isDeleteDialogVisible = true)
        }

        ClassDetailUiAction.ManageSheetDismiss -> state.copy(isManageSheetVisible = false)

        ClassDetailUiAction.DeleteConfirm -> {
            state.copy(isDeleteDialogVisible = false, isRequesting = true)
        }

        ClassDetailUiAction.DeleteDialogDismiss -> state.copy(isDeleteDialogVisible = false)
    }

internal fun reduce(state: ClassDetailUiState, mutation: ClassDetailMutation): ClassDetailUiState {
    val reduced = when (mutation) {
        ClassDetailMutation.RequestFailed -> state

        is ClassDetailMutation.ClassDetailLoaded -> {
            state.copy(isLoading = false, classInfo = mutation.classInfo, battle = mutation.battle)
        }

        ClassDetailMutation.ClassDetailLoadFailed -> {
            state.copy(isLoading = false, classInfo = null, battle = null)
        }
    }
    return if (mutation is ClassDetailMutation.RequestFinished) reduced.copy(isRequesting = false) else reduced
}