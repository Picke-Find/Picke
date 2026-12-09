package com.picke.presentation.ui.classroom

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.picke.domain.feature.classroom.model.ClassTicketBoard
import com.picke.domain.feature.classroom.usecase.GetMyClassTicketUseCase
import com.picke.presentation.ui.classroom.model.ClassMutation
import com.picke.presentation.ui.classroom.model.ClassTicketDialog
import com.picke.presentation.ui.classroom.model.ClassUiAction
import com.picke.presentation.ui.classroom.model.ClassUiEvent
import com.picke.presentation.ui.classroom.model.ClassUiState
import com.picke.presentation.ui.my.ticket.model.ClassTicketStatus
import com.picke.presentation.ui.my.ticket.model.toUiModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ClassViewModel(
    private val getMyClassTicketUseCase: GetMyClassTicketUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ClassUiState())
    val uiState: StateFlow<ClassUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<ClassUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<ClassUiEvent> = _uiEvent.receiveAsFlow()

    fun onAction(action: ClassUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(state: ClassUiState, action: ClassUiAction) {
        when (action) {
            is ClassUiAction.StateOnly -> Unit

            ClassUiAction.BackClick -> sendEvent(ClassUiEvent.NavigateBack)

            ClassUiAction.JoinClick -> sendEvent(ClassUiEvent.NavigateToClassJoin)

            ClassUiAction.MyClassClick -> sendEvent(ClassUiEvent.NavigateToMyClass)

            ClassUiAction.CreateClick -> checkTicket(state)

            ClassUiAction.TicketClick -> sendEvent(ClassUiEvent.NavigateToTicket)

            ClassUiAction.TicketDialogRegisterClick -> sendEvent(ClassUiEvent.NavigateToTicketRegister)
        }
    }

    private fun sendEvent(event: ClassUiEvent) {
        _uiEvent.trySend(event)
    }

    private fun checkTicket(state: ClassUiState) {
        if (state.isRequesting) return

        viewModelScope.launch {
            getMyClassTicketUseCase()
                .onSuccess { ticket ->
                    val ticketDialog = ticket.toTicketDialog()
                    _uiState.update { reduce(it, ClassMutation.TicketChecked(ticketDialog)) }
                    if (ticketDialog == null) sendEvent(ClassUiEvent.NavigateToClassCreate)
                }
                .onFailure {
                    _uiState.update { reduce(it, ClassMutation.RequestFailed) }
                    sendEvent(ClassUiEvent.ShowLoadFailedToast)
                }
        }
    }

    private fun ClassTicketBoard?.toTicketDialog(): ClassTicketDialog? =
        when (this?.toUiModel()?.status) {
            ClassTicketStatus.ACTIVE -> null
            ClassTicketStatus.EXPIRED -> ClassTicketDialog.EXPIRED
            null -> ClassTicketDialog.NO_TICKET
        }
}