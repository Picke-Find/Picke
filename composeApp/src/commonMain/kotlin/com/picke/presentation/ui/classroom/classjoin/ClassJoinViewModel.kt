package com.picke.presentation.ui.classroom.classjoin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.picke.domain.common.exception.ApiErrorException
import com.picke.domain.feature.classroom.usecase.JoinClassUseCase
import com.picke.domain.feature.classroom.usecase.PreviewClassJoinUseCase
import com.picke.presentation.ui.classroom.classjoin.model.ClassJoinDialog
import com.picke.presentation.ui.classroom.classjoin.model.ClassJoinMutation
import com.picke.presentation.ui.classroom.classjoin.model.ClassJoinStep
import com.picke.presentation.ui.classroom.classjoin.model.ClassJoinUiAction
import com.picke.presentation.ui.classroom.classjoin.model.ClassJoinUiEvent
import com.picke.presentation.ui.classroom.classjoin.model.ClassJoinUiState
import com.picke.presentation.ui.classroom.model.ClassErrorCode
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ClassJoinViewModel(
    private val previewClassJoinUseCase: PreviewClassJoinUseCase,
    private val joinClassUseCase: JoinClassUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ClassJoinUiState())
    val uiState: StateFlow<ClassJoinUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<ClassJoinUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<ClassJoinUiEvent> = _uiEvent.receiveAsFlow()

    fun onAction(action: ClassJoinUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(state: ClassJoinUiState, action: ClassJoinUiAction) {
        when (action) {
            is ClassJoinUiAction.StateOnly -> Unit

            ClassJoinUiAction.BackClick -> navigateBack(state)

            ClassJoinUiAction.NextClick -> submitStep(state)
        }
    }

    private fun sendEvent(event: ClassJoinUiEvent) {
        _uiEvent.trySend(event)
    }

    private fun navigateBack(state: ClassJoinUiState) {
        if (state.step != ClassJoinStep.CODE) return

        sendEvent(ClassJoinUiEvent.NavigateBack)
    }

    private fun submitStep(state: ClassJoinUiState) {
        if (!state.isNextEnabled) return

        when (state.step) {
            ClassJoinStep.CODE -> verifyCode(state.code)
            ClassJoinStep.NAME -> joinClass(code = state.code, name = state.name.trim())
        }
    }

    private fun verifyCode(code: String) {
        viewModelScope.launch {
            previewClassJoinUseCase(code)
                .onSuccess { _uiState.update { reduce(it, ClassJoinMutation.CodeVerified) } }
                .onFailure { exception -> failRequest(exception) }
        }
    }

    private fun joinClass(code: String, name: String) {
        viewModelScope.launch {
            joinClassUseCase(code, name)
                .onSuccess { classDetail ->
                    sendEvent(ClassJoinUiEvent.NavigateToClassDetail(classDetail.classId))
                }
                .onFailure { exception -> failRequest(exception) }
        }
    }

    private fun failRequest(exception: Throwable) {
        val mutation = exception.toJoinMutation()
        _uiState.update { reduce(it, mutation) }
        if (mutation == ClassJoinMutation.RequestFailed) {
            sendEvent(ClassJoinUiEvent.ShowActionFailedToast)
        }
    }

    private fun Throwable.toJoinMutation(): ClassJoinMutation =
        when ((this as? ApiErrorException)?.code) {
            ClassErrorCode.CLASS_409_NAME -> ClassJoinMutation.NameDuplicated

            ClassErrorCode.CLASS_404_CODE -> ClassJoinMutation.JoinFailed(ClassJoinDialog.INVALID_CODE)

            ClassErrorCode.CLASS_403_REMOVED -> ClassJoinMutation.JoinFailed(ClassJoinDialog.MEMBER_REMOVED)

            ClassErrorCode.CLASS_409_FULL -> ClassJoinMutation.JoinFailed(ClassJoinDialog.CLASS_FULL)

            ClassErrorCode.CLASS_409_CLOSED -> ClassJoinMutation.JoinFailed(ClassJoinDialog.CLASS_CLOSED)

            ClassErrorCode.CLASS_409_TICKET_ENDED -> ClassJoinMutation.JoinFailed(ClassJoinDialog.TICKET_ENDED)

            ClassErrorCode.CLASS_409_DELETED -> ClassJoinMutation.JoinFailed(ClassJoinDialog.CLASS_DELETED)

            ClassErrorCode.CLASS_409_JOINED,
            ClassErrorCode.CLASS_409_OWNER -> ClassJoinMutation.JoinFailed(ClassJoinDialog.ALREADY_JOINED)

            else -> ClassJoinMutation.RequestFailed
        }
}