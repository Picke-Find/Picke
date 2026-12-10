package com.picke.presentation.ui.classroom.classdetail

import com.picke.presentation.ui.classroom.classdetail.model.ClassDetailMutation
import com.picke.presentation.ui.classroom.classdetail.model.ClassDetailUiAction
import com.picke.presentation.ui.classroom.classdetail.model.ClassDetailUiState

internal fun reduce(state: ClassDetailUiState, action: ClassDetailUiAction): ClassDetailUiState =
    when (action) {
        is ClassDetailUiAction.SideEffectOnly -> state

        ClassDetailUiAction.MoreClick -> state.copy(isManageSheetVisible = true)

        ClassDetailUiAction.BattleClick -> if (state.isBattleClickEnabled) state.copy(isRequesting = true) else state

        ClassDetailUiAction.ManageEditClick -> state.copy(isManageSheetVisible = false)

        ClassDetailUiAction.ManageShareCodeClick -> state.copy(isManageSheetVisible = false)

        ClassDetailUiAction.ManageDeleteClick -> {
            state.copy(isManageSheetVisible = false, isDeleteDialogVisible = true)
        }

        ClassDetailUiAction.ManageLeaveClick -> {
            state.copy(isManageSheetVisible = false, isLeaveDialogVisible = true)
        }

        ClassDetailUiAction.ManageSheetDismiss -> state.copy(isManageSheetVisible = false)

        ClassDetailUiAction.DeleteConfirm -> {
            state.copy(isDeleteDialogVisible = false, isRequesting = true)
        }

        ClassDetailUiAction.DeleteDialogDismiss -> state.copy(isDeleteDialogVisible = false)

        ClassDetailUiAction.LeaveConfirm -> {
            state.copy(isLeaveDialogVisible = false, isRequesting = true)
        }

        ClassDetailUiAction.LeaveDialogDismiss -> state.copy(isLeaveDialogVisible = false)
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

        ClassDetailMutation.BattleStepLoaded -> state

        ClassDetailMutation.MemberRemoved -> {
            val memberCount = (state.classInfo?.activeMemberCount ?: 0) - 1
            state.copy(classInfo = state.classInfo?.copy(activeMemberCount = memberCount))
        }

        is ClassDetailMutation.ClassUpdated -> {
            val classInfo =
                state.classInfo?.copy(title = mutation.title, deadline = mutation.deadline)
            state.copy(classInfo = classInfo)
        }
    }
    return if (mutation is ClassDetailMutation.RequestFinished) reduced.copy(isRequesting = false) else reduced
}