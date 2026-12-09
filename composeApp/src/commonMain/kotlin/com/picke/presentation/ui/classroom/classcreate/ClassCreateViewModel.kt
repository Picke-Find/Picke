package com.picke.presentation.ui.classroom.classcreate

import androidx.lifecycle.ViewModel
import com.picke.presentation.ui.classroom.classcreate.model.ClassCreateUiAction
import com.picke.presentation.ui.classroom.classcreate.model.ClassCreateUiEvent
import com.picke.presentation.ui.classroom.classcreate.model.ClassCreateUiState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update

class ClassCreateViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ClassCreateUiState())
    val uiState: StateFlow<ClassCreateUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<ClassCreateUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<ClassCreateUiEvent> = _uiEvent.receiveAsFlow()

    fun onAction(action: ClassCreateUiAction) {
        _uiState.update { reduce(it, action) }
        handleSideEffect(action)
    }

    private fun handleSideEffect(action: ClassCreateUiAction) {
        when (action) {
            is ClassCreateUiAction.StateOnly -> Unit

            ClassCreateUiAction.BackClick -> sendEvent(ClassCreateUiEvent.NavigateBack)
        }
    }

    private fun sendEvent(event: ClassCreateUiEvent) {
        _uiEvent.trySend(event)
    }
}