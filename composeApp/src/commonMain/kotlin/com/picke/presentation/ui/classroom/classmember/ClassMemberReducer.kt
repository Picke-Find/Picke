package com.picke.presentation.ui.classroom.classmember

import com.picke.presentation.ui.classroom.classmember.model.ClassMemberMutation
import com.picke.presentation.ui.classroom.classmember.model.ClassMemberUiAction
import com.picke.presentation.ui.classroom.classmember.model.ClassMemberUiState

internal fun reduce(state: ClassMemberUiState, action: ClassMemberUiAction): ClassMemberUiState =
    when (action) {
        is ClassMemberUiAction.SideEffectOnly -> state

        is ClassMemberUiAction.QueryChange -> state.copy(query = action.query)
    }

internal fun reduce(state: ClassMemberUiState, mutation: ClassMemberMutation): ClassMemberUiState =
    when (mutation) {
        is ClassMemberMutation.MembersLoaded -> {
            state.copy(
                isLoading = false,
                capacity = mutation.capacity,
                members = mutation.members
            )
        }

        ClassMemberMutation.MembersLoadFailed -> state.copy(isLoading = false, members = null)
    }