package com.picke.presentation.ui.classroom.model

sealed interface ClassUiEvent {

    data object NavigateBack : ClassUiEvent

    data object NavigateToClassJoin : ClassUiEvent

    data object NavigateToMyClass : ClassUiEvent

    data object NavigateToClassCreate : ClassUiEvent

    data object NavigateToTicket : ClassUiEvent

    data object NavigateToTicketRegister : ClassUiEvent

    data object ShowLoadFailedToast : ClassUiEvent
}