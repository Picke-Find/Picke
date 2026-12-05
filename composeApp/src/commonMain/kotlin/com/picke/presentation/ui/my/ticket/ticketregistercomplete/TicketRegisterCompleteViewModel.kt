package com.picke.presentation.ui.my.ticket.ticketregistercomplete

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.picke.domain.feature.classroom.usecase.GetMyClassTicketUseCase
import com.picke.presentation.ui.my.ticket.model.toUiModel
import com.picke.presentation.ui.my.ticket.ticketregistercomplete.model.TicketRegisterCompleteMutation
import com.picke.presentation.ui.my.ticket.ticketregistercomplete.model.TicketRegisterCompleteUiAction
import com.picke.presentation.ui.my.ticket.ticketregistercomplete.model.TicketRegisterCompleteUiEvent
import com.picke.presentation.ui.my.ticket.ticketregistercomplete.model.TicketRegisterCompleteUiState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TicketRegisterCompleteViewModel(
    private val getMyClassTicketUseCase: GetMyClassTicketUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(TicketRegisterCompleteUiState())
    val uiState: StateFlow<TicketRegisterCompleteUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<TicketRegisterCompleteUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<TicketRegisterCompleteUiEvent> = _uiEvent.receiveAsFlow()

    init {
        fetchTicket()
    }

    fun onAction(action: TicketRegisterCompleteUiAction) {
        when (action) {
            TicketRegisterCompleteUiAction.BackClick -> sendEvent(TicketRegisterCompleteUiEvent.NavigateBack)

            TicketRegisterCompleteUiAction.TicketCheckClick -> {
                sendEvent(TicketRegisterCompleteUiEvent.NavigateToTicket)
            }
        }
    }

    private fun sendEvent(event: TicketRegisterCompleteUiEvent) {
        _uiEvent.trySend(event)
    }

    private fun fetchTicket() {
        viewModelScope.launch {
            getMyClassTicketUseCase()
                .onSuccess { ticket ->
                    if (ticket == null) {
                        failFetch()
                        return@onSuccess
                    }

                    val mutation = TicketRegisterCompleteMutation.TicketLoaded(ticket.toUiModel())
                    _uiState.update { reduce(it, mutation) }
                }
                .onFailure { failFetch() }
        }
    }

    private fun failFetch() {
        _uiState.update { reduce(it, TicketRegisterCompleteMutation.TicketLoadFailed) }
        sendEvent(TicketRegisterCompleteUiEvent.ShowLoadFailedToast)
    }
}