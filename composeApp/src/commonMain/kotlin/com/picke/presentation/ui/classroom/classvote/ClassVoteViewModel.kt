package com.picke.presentation.ui.classroom.classvote

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.picke.domain.feature.classroom.usecase.GetClassBattleUseCase
import com.picke.domain.feature.classroom.usecase.GetClassDetailUseCase
import com.picke.domain.feature.classroom.usecase.SubmitClassPostVoteUseCase
import com.picke.presentation.navigation.AppRoute
import com.picke.presentation.ui.classroom.classvote.model.ClassVoteMutation
import com.picke.presentation.ui.classroom.classvote.model.ClassVoteUiAction
import com.picke.presentation.ui.classroom.classvote.model.ClassVoteUiEvent
import com.picke.presentation.ui.classroom.classvote.model.ClassVoteUiState
import com.picke.presentation.ui.classroom.classvote.model.toClassVoteUiModel
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ClassVoteViewModel(
    savedStateHandle: SavedStateHandle,
    private val getClassDetailUseCase: GetClassDetailUseCase,
    private val getClassBattleUseCase: GetClassBattleUseCase,
    private val submitClassPostVoteUseCase: SubmitClassPostVoteUseCase
) : ViewModel() {

    private val classId: Long = savedStateHandle.toRoute<AppRoute.ClassPostVote>().classId

    private val _uiState = MutableStateFlow(ClassVoteUiState())
    val uiState: StateFlow<ClassVoteUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<ClassVoteUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<ClassVoteUiEvent> = _uiEvent.receiveAsFlow()

    init {
        fetchClassVote()
    }

    fun onAction(action: ClassVoteUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(state: ClassVoteUiState, action: ClassVoteUiAction) {
        when (action) {
            is ClassVoteUiAction.StateOnly -> Unit

            ClassVoteUiAction.BackClick -> sendEvent(ClassVoteUiEvent.NavigateBack)

            ClassVoteUiAction.SubmitClick -> submitVote(state)
        }
    }

    private fun sendEvent(event: ClassVoteUiEvent) {
        _uiEvent.trySend(event)
    }

    private fun fetchClassVote() {
        viewModelScope.launch {
            val classDetailDeferred = async { getClassDetailUseCase(classId) }
            val classBattleDeferred = async { getClassBattleUseCase(classId) }
            val classDetail = classDetailDeferred.await().getOrNull()
            val classBattle = classBattleDeferred.await().getOrNull()

            if (classDetail == null || classBattle == null) {
                _uiState.update { reduce(it, ClassVoteMutation.ClassVoteLoadFailed) }
                sendEvent(ClassVoteUiEvent.ShowLoadFailedToast)
                return@launch
            }

            val classVote = classBattle.toClassVoteUiModel(classDetail)
            _uiState.update { reduce(it, ClassVoteMutation.ClassVoteLoaded(classVote)) }
        }
    }

    private fun submitVote(state: ClassVoteUiState) {
        if (!state.isSubmitEnabled) return

        val classVote = state.classVote ?: return
        val optionId = state.selectedOptionId ?: return

        viewModelScope.launch {
            submitClassPostVoteUseCase(classId, optionId)
                .onSuccess {
                    val event = ClassVoteUiEvent.NavigateToPerspective(
                        battleId = classVote.battleId,
                        classId = classId
                    )
                    sendEvent(event)
                }
                .onFailure {
                    _uiState.update { reduce(it, ClassVoteMutation.RequestFailed) }
                    sendEvent(ClassVoteUiEvent.ShowActionFailedToast)
                }
        }
    }
}