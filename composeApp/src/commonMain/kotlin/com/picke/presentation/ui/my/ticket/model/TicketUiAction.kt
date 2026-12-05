package com.picke.presentation.ui.my.ticket.model

sealed interface TicketUiAction {

    sealed interface SideEffectOnly : TicketUiAction

    data object BackClick : SideEffectOnly

    data object AddRegisterClick : SideEffectOnly
}