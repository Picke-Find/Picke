package com.picke.presentation.ui.classroom.myclass

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.picke.domain.feature.classroom.usecase.GetMyClassesUseCase
import com.picke.presentation.ui.classroom.myclass.model.MyClassMutation
import com.picke.presentation.ui.classroom.myclass.model.MyClassUiAction
import com.picke.presentation.ui.classroom.myclass.model.MyClassUiEvent
import com.picke.presentation.ui.classroom.myclass.model.MyClassUiState
import com.picke.presentation.ui.classroom.myclass.model.toUiModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MyClassViewModel(
    private val getMyClassesUseCase: GetMyClassesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(MyClassUiState())
    val uiState: StateFlow<MyClassUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<MyClassUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<MyClassUiEvent> = _uiEvent.receiveAsFlow()

    init {
        fetchClasses()
    }

    fun onAction(action: MyClassUiAction) {
        _uiState.update { reduce(it, action) }
        handleSideEffect(action)
    }

    private fun handleSideEffect(action: MyClassUiAction) {
        when (action) {
            is MyClassUiAction.StateOnly -> Unit

            MyClassUiAction.BackClick -> sendEvent(MyClassUiEvent.NavigateBack)

            is MyClassUiAction.ClassClick -> sendEvent(MyClassUiEvent.NavigateToClassDetail(action.classId))
        }
    }

    private fun sendEvent(event: MyClassUiEvent) {
        _uiEvent.trySend(event)
    }

    private fun fetchClasses() {
        viewModelScope.launch {
            getMyClassesUseCase()
                .onSuccess { classes ->
                    val classUiModels = classes.map { it.toUiModel() }
                    _uiState.update { reduce(it, MyClassMutation.ClassesLoaded(classUiModels)) }
                }
                .onFailure {
                    _uiState.update { reduce(it, MyClassMutation.ClassesLoadFailed) }
                    sendEvent(MyClassUiEvent.ShowLoadFailedToast)
                }
        }
    }
}