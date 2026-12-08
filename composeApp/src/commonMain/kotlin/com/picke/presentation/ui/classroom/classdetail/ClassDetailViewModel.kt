package com.picke.presentation.ui.classroom.classdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.picke.domain.feature.classroom.usecase.GetClassBattleUseCase
import com.picke.domain.feature.classroom.usecase.GetClassDetailUseCase
import com.picke.presentation.navigation.AppRoute
import com.picke.presentation.ui.classroom.classdetail.model.ClassDetailMutation
import com.picke.presentation.ui.classroom.classdetail.model.ClassDetailUiAction
import com.picke.presentation.ui.classroom.classdetail.model.ClassDetailUiEvent
import com.picke.presentation.ui.classroom.classdetail.model.ClassDetailUiState
import com.picke.presentation.ui.classroom.classdetail.model.toUiModel
import com.picke.presentation.ui.classroom.model.ClassBattleType
import com.picke.presentation.ui.classroom.model.toUiModel
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ClassDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val getClassDetailUseCase: GetClassDetailUseCase,
    private val getClassBattleUseCase: GetClassBattleUseCase
) : ViewModel() {

    private val classId: Long = savedStateHandle.toRoute<AppRoute.ClassDetail>().classId

    private val _uiState = MutableStateFlow(ClassDetailUiState())
    val uiState: StateFlow<ClassDetailUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<ClassDetailUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<ClassDetailUiEvent> = _uiEvent.receiveAsFlow()

    init {
        fetchClassDetail()
    }

    fun onAction(action: ClassDetailUiAction) {
        _uiState.update { reduce(it, action) }
        handleSideEffect(action)
    }

    private fun handleSideEffect(action: ClassDetailUiAction) {
        when (action) {
            is ClassDetailUiAction.StateOnly -> Unit

            ClassDetailUiAction.BackClick -> sendEvent(ClassDetailUiEvent.NavigateBack)
        }
    }

    private fun sendEvent(event: ClassDetailUiEvent) {
        _uiEvent.trySend(event)
    }

    private fun fetchClassDetail() {
        viewModelScope.launch {
            val classDetailDeferred = async { getClassDetailUseCase(classId) }
            val classBattleDeferred = async { getClassBattleUseCase(classId) }
            val classDetail = classDetailDeferred.await().getOrNull()
            val classBattle = classBattleDeferred.await().getOrNull()

            if (classDetail == null || classBattle == null) {
                _uiState.update { reduce(it, ClassDetailMutation.ClassDetailLoadFailed) }
                sendEvent(ClassDetailUiEvent.ShowLoadFailedToast)
                return@launch
            }

            val battleType = ClassBattleType.from(classDetail.battleType)
            val mutation = ClassDetailMutation.ClassDetailLoaded(
                classInfo = classDetail.toUiModel(),
                battle = classBattle.toUiModel(battleType)
            )
            _uiState.update { reduce(it, mutation) }
        }
    }
}