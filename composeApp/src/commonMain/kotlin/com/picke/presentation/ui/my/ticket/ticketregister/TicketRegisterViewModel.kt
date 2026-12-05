package com.picke.presentation.ui.my.ticket.ticketregister

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.picke.domain.common.exception.ApiErrorException
import com.picke.domain.feature.classroom.usecase.GetMyClassTicketUseCase
import com.picke.domain.feature.classroom.usecase.PreviewClassTicketUseCase
import com.picke.domain.feature.classroom.usecase.RegisterClassTicketUseCase
import com.picke.presentation.ui.my.ticket.model.ClassTicketStatus
import com.picke.presentation.ui.my.ticket.model.TicketErrorCode
import com.picke.presentation.ui.my.ticket.model.toUiModel
import com.picke.presentation.ui.my.ticket.ticketregister.model.TicketRegisterDialog
import com.picke.presentation.ui.my.ticket.ticketregister.model.TicketRegisterMutation
import com.picke.presentation.ui.my.ticket.ticketregister.model.TicketRegisterStep
import com.picke.presentation.ui.my.ticket.ticketregister.model.TicketRegisterUiAction
import com.picke.presentation.ui.my.ticket.ticketregister.model.TicketRegisterUiEvent
import com.picke.presentation.ui.my.ticket.ticketregister.model.TicketRegisterUiState
import com.picke.presentation.ui.my.ticket.ticketregister.model.toUiModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TicketRegisterViewModel(
    private val previewClassTicketUseCase: PreviewClassTicketUseCase,
    private val getMyClassTicketUseCase: GetMyClassTicketUseCase,
    private val registerClassTicketUseCase: RegisterClassTicketUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(TicketRegisterUiState())
    val uiState: StateFlow<TicketRegisterUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<TicketRegisterUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<TicketRegisterUiEvent> = _uiEvent.receiveAsFlow()

    fun onAction(action: TicketRegisterUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(state: TicketRegisterUiState, action: TicketRegisterUiAction) {
        when (action) {
            is TicketRegisterUiAction.StateOnly -> Unit

            TicketRegisterUiAction.BackClick -> navigateBack(state)

            TicketRegisterUiAction.CodeCheckClick -> verifyCode(state)

            TicketRegisterUiAction.RegisterClick -> registerTicket(state)

            TicketRegisterUiAction.DialogBackClick -> sendEvent(TicketRegisterUiEvent.NavigateBack)
        }
    }

    private fun sendEvent(event: TicketRegisterUiEvent) {
        _uiEvent.trySend(event)
    }

    private fun navigateBack(state: TicketRegisterUiState) {
        if (state.step != TicketRegisterStep.CODE) return

        sendEvent(TicketRegisterUiEvent.NavigateBack)
    }

    private fun verifyCode(state: TicketRegisterUiState) {
        if (!state.isCodeCheckEnabled) return

        viewModelScope.launch {
            previewClassTicketUseCase(state.code)
                .onSuccess { ticketPreview ->
                    if (ticketPreview.registeredByMe) {
                        checkMyTicket()
                        return@onSuccess
                    }

                    val mutation = TicketRegisterMutation.CodeVerified(ticketPreview.toUiModel())
                    _uiState.update { reduce(it, mutation) }
                }
                .onFailure { exception -> failRequest(exception.toRegisterDialog()) }
        }
    }

    private suspend fun checkMyTicket() {
        getMyClassTicketUseCase()
            .onSuccess { ticket ->
                val ticketStatus = ticket?.toUiModel()?.status
                when (ticketStatus) {
                    ClassTicketStatus.ACTIVE -> sendEvent(TicketRegisterUiEvent.NavigateToTicket)

                    ClassTicketStatus.EXPIRED -> failRequest(TicketRegisterDialog.EXPIRED)

                    null -> failRequest(TicketRegisterDialog.REGISTER_FAILED)
                }
            }
            .onFailure { failRequest(TicketRegisterDialog.REGISTER_FAILED) }
    }

    private fun registerTicket(state: TicketRegisterUiState) {
        if (!state.isRegisterEnabled) return

        viewModelScope.launch {
            registerClassTicketUseCase(state.code)
                .onSuccess { sendEvent(TicketRegisterUiEvent.NavigateToRegisterComplete) }
                .onFailure { exception -> failRequest(exception.toRegisterDialog()) }
        }
    }

    private fun failRequest(dialog: TicketRegisterDialog) {
        val mutation = TicketRegisterMutation.RequestFailed(dialog)
        _uiState.update { reduce(it, mutation) }
    }

    private fun Throwable.toRegisterDialog(): TicketRegisterDialog =
        when ((this as? ApiErrorException)?.code) {
            TicketErrorCode.TICKET_409_CLAIMED -> TicketRegisterDialog.ALREADY_REGISTERED

            TicketErrorCode.COMMON_400,
            TicketErrorCode.TICKET_404_CODE,
            TicketErrorCode.TICKET_409_REVOKED -> TicketRegisterDialog.INVALID_CODE

            TicketErrorCode.TICKET_409_REG_EXP -> TicketRegisterDialog.EXPIRED

            TicketErrorCode.TICKET_429_LOCKED -> TicketRegisterDialog.LOCKED

            TicketErrorCode.TICKET_409_ACTIVE -> TicketRegisterDialog.ACTIVE

            else -> TicketRegisterDialog.REGISTER_FAILED
        }
}