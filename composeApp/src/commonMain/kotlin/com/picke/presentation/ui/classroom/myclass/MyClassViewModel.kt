package com.picke.presentation.ui.classroom.myclass

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.picke.domain.feature.classroom.usecase.DeleteClassUseCase
import com.picke.domain.feature.classroom.usecase.GetMyClassesUseCase
import com.picke.domain.feature.classroom.usecase.LeaveClassUseCase
import com.picke.presentation.ui.classroom.ClassChangeBus
import com.picke.presentation.ui.classroom.model.ClassChange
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
    private val getMyClassesUseCase: GetMyClassesUseCase,
    private val deleteClassUseCase: DeleteClassUseCase,
    private val leaveClassUseCase: LeaveClassUseCase,
    private val classChangeBus: ClassChangeBus
) : ViewModel() {

    private val _uiState = MutableStateFlow(MyClassUiState())
    val uiState: StateFlow<MyClassUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<MyClassUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<MyClassUiEvent> = _uiEvent.receiveAsFlow()

    init {
        observeClassChanges()
        fetchClasses()
    }

    fun onAction(action: MyClassUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(state: MyClassUiState, action: MyClassUiAction) {
        when (action) {
            is MyClassUiAction.StateOnly -> Unit

            MyClassUiAction.BackClick -> sendEvent(MyClassUiEvent.NavigateBack)

            is MyClassUiAction.ClassClick -> sendEvent(MyClassUiEvent.NavigateToClassDetail(action.classId))

            MyClassUiAction.ManageEditClick -> navigateToClassEdit(state)

            MyClassUiAction.ManageShareCodeClick -> navigateToClassShare(state)

            MyClassUiAction.DeleteConfirm -> deleteClass(state)

            MyClassUiAction.LeaveConfirm -> leaveClass(state)
        }
    }

    private fun sendEvent(event: MyClassUiEvent) {
        _uiEvent.trySend(event)
    }

    private fun observeClassChanges() {
        viewModelScope.launch {
            classChangeBus.changes.collect { change ->
                when (change) {
                    is ClassChange.Deleted -> {
                        _uiState.update { reduce(it, MyClassMutation.ClassDeleted(change.classId)) }
                    }

                    is ClassChange.Left -> {
                        _uiState.update { reduce(it, MyClassMutation.ClassLeft(change.classId)) }
                    }

                    is ClassChange.MemberRemoved -> {
                        _uiState.update { reduce(it, MyClassMutation.MemberRemoved(change.classId)) }
                    }

                    is ClassChange.Updated -> {
                        val mutation = MyClassMutation.ClassUpdated(
                            classId = change.classId,
                            title = change.title,
                            deadline = change.deadline
                        )
                        _uiState.update { reduce(it, mutation) }
                    }
                }
            }
        }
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

    private fun navigateToClassEdit(state: MyClassUiState) {
        val managingClass = state.managingClass ?: return

        if (managingClass.isInProgress) {
            sendEvent(MyClassUiEvent.NavigateToClassEdit(managingClass.id))
        } else {
            sendEvent(MyClassUiEvent.ShowClassClosedToast)
        }
    }

    private fun navigateToClassShare(state: MyClassUiState) {
        val classId = state.managingClassId ?: return

        sendEvent(MyClassUiEvent.NavigateToClassShare(classId))
    }

    private fun deleteClass(state: MyClassUiState) {
        if (state.isRequesting) return
        val classId = state.managingClassId ?: return

        viewModelScope.launch {
            deleteClassUseCase(classId)
                .onSuccess {
                    _uiState.update { reduce(it, MyClassMutation.ClassDeleted(classId)) }
                }
                .onFailure {
                    _uiState.update { reduce(it, MyClassMutation.RequestFailed) }
                    sendEvent(MyClassUiEvent.ShowActionFailedToast)
                }
        }
    }

    private fun leaveClass(state: MyClassUiState) {
        if (state.isRequesting) return
        val classId = state.managingClassId ?: return

        viewModelScope.launch {
            leaveClassUseCase(classId)
                .onSuccess {
                    _uiState.update { reduce(it, MyClassMutation.ClassLeft(classId)) }
                }
                .onFailure {
                    _uiState.update { reduce(it, MyClassMutation.RequestFailed) }
                    sendEvent(MyClassUiEvent.ShowActionFailedToast)
                }
        }
    }
}