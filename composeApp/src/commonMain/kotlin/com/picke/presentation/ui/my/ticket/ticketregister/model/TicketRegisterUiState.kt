package com.picke.presentation.ui.my.ticket.ticketregister.model

data class TicketRegisterUiState(
    val step: TicketRegisterStep = TicketRegisterStep.CODE,
    val code: String = "",
    val ticket: TicketPreviewUiModel? = null,
    val dialog: TicketRegisterDialog? = null,
    val isRequesting: Boolean = false
) {
    val isCodeCheckEnabled: Boolean
        get() = !isRequesting && code.isNotBlank()

    val isRegisterEnabled: Boolean
        get() = !isRequesting && ticket != null
}