package com.picke.presentation.ui.my.ticket.ticketregistercomplete.model

import com.picke.presentation.ui.my.ticket.model.TicketUiModel

data class TicketRegisterCompleteUiState(
    val isLoading: Boolean = true,
    val ticket: TicketUiModel? = null
)