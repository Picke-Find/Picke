package com.picke.presentation.ui.my.ticket

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.picke.domain.feature.classroom.usecase.GetMyClassTicketUseCase
import com.picke.presentation.ui.my.ticket.model.ClassTicketStatus
import com.picke.presentation.ui.my.ticket.model.TicketMutation
import com.picke.presentation.ui.my.ticket.model.TicketUiAction
import com.picke.presentation.ui.my.ticket.model.TicketUiEvent
import com.picke.presentation.ui.my.ticket.model.TicketUiState
import com.picke.presentation.ui.my.ticket.model.toUiModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TicketViewModel(
    private val getMyClassTicketUseCase: GetMyClassTicketUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(TicketUiState())
    val uiState: StateFlow<TicketUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<TicketUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<TicketUiEvent> = _uiEvent.receiveAsFlow()

    init {
        fetchTickets()
    }

    fun onAction(action: TicketUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(state: TicketUiState, action: TicketUiAction) {
        when (action) {
            TicketUiAction.BackClick -> sendEvent(TicketUiEvent.NavigateBack)

            TicketUiAction.AddRegisterClick -> sendEvent(TicketUiEvent.NavigateToRegister)
        }
    }

    private fun sendEvent(event: TicketUiEvent) {
        _uiEvent.trySend(event)
    }

    private fun fetchTickets() {
        viewModelScope.launch {
            getMyClassTicketUseCase()
                .onSuccess { ticket ->
                    val ticketUiModel = ticket?.toUiModel()
                    if (ticketUiModel == null || ticketUiModel.status != ClassTicketStatus.ACTIVE) {
                        sendEvent(TicketUiEvent.ReplaceWithRegister)
                        return@onSuccess
                    }

                    val mutation = TicketMutation.TicketsLoaded(listOf(ticketUiModel))
                    _uiState.update { reduce(it, mutation) }
                }
                .onFailure {
                    sendEvent(TicketUiEvent.ShowLoadFailedToast)
                    sendEvent(TicketUiEvent.NavigateBackAfterLoadFailed)
                }
        }
    }
}