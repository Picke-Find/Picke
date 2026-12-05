package com.picke.presentation.ui.my.ticket.ticketregister.model

internal sealed interface TicketRegisterMutation {

    sealed interface RequestFinished : TicketRegisterMutation

    data class RequestFailed(val dialog: TicketRegisterDialog) : RequestFinished

    data class CodeVerified(val ticket: TicketPreviewUiModel) : RequestFinished
}