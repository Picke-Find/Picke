package com.picke.presentation.ui.classroom

import com.picke.presentation.ui.classroom.model.ClassMutation
import com.picke.presentation.ui.classroom.model.ClassUiAction
import com.picke.presentation.ui.classroom.model.ClassUiState

internal fun reduce(state: ClassUiState, action: ClassUiAction): ClassUiState =
    when (action) {
        is ClassUiAction.SideEffectOnly -> state

        ClassUiAction.CreateClick -> state.copy(isRequesting = true)

        ClassUiAction.TicketDialogRegisterClick -> state.copy(ticketDialog = null)

        ClassUiAction.TicketDialogDismiss -> state.copy(ticketDialog = null)
    }

internal fun reduce(state: ClassUiState, mutation: ClassMutation): ClassUiState {
    val reduced = when (mutation) {
        ClassMutation.RequestFailed -> state

        is ClassMutation.TicketChecked -> state.copy(ticketDialog = mutation.ticketDialog)
    }

    return reduced.copy(isRequesting = false)
}