package com.picke.presentation.ui.my.ticket.ticketregister.model

sealed interface TicketRegisterUiEvent {

    data object NavigateBack : TicketRegisterUiEvent

    data object NavigateToTicket : TicketRegisterUiEvent

    data object NavigateToRegisterComplete : TicketRegisterUiEvent
}