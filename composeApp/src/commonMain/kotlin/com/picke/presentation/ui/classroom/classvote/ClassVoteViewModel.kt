package com.picke.presentation.ui.classroom.classvote

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.picke.domain.feature.classroom.usecase.GetClassBattleUseCase
import com.picke.domain.feature.classroom.usecase.GetClassDetailUseCase
import com.picke.domain.feature.classroom.usecase.SubmitClassPostVoteUseCase
import com.picke.domain.feature.classroom.usecase.SubmitClassPreVoteUseCase
import com.picke.presentation.navigation.AppRoute
import com.picke.presentation.ui.classroom.classvote.model.ClassVoteMutation
import com.picke.presentation.ui.classroom.classvote.model.ClassVoteType
import com.picke.presentation.ui.classroom.classvote.model.ClassVoteUiAction
import com.picke.presentation.ui.classroom.classvote.model.ClassVoteUiEvent
import com.picke.presentation.ui.classroom.classvote.model.ClassVoteUiModel
import com.picke.presentation.ui.classroom.classvote.model.ClassVoteUiState
import com.picke.presentation.ui.classroom.classvote.model.toClassVoteUiModel
import com.picke.presentation.ui.vote.model.VoteType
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
    classVoteType: ClassVoteType,
    savedStateHandle: SavedStateHandle,
    private val getClassDetailUseCase: GetClassDetailUseCase,
    private val getClassBattleUseCase: GetClassBattleUseCase,
    private val submitClassPreVoteUseCase: SubmitClassPreVoteUseCase,
    private val submitClassPostVoteUseCase: SubmitClassPostVoteUseCase
) : ViewModel() {

    private val classId: Long = when (classVoteType) {
        ClassVoteType.PRE -> savedStateHandle.toRoute<AppRoute.ClassPreVote>().classId
        ClassVoteType.POST -> savedStateHandle.toRoute<AppRoute.ClassPostVote>().classId
        ClassVoteType.RESULT -> savedStateHandle.toRoute<AppRoute.ClassVoteResult>().classId
    }

    private val _uiState = MutableStateFlow(ClassVoteUiState(classVoteType = classVoteType))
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

            ClassVoteUiAction.ResultClick -> showResult(state)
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
            submitVoteRequest(state.classVoteType.voteType, optionId)
                .onSuccess { sendEvent(nextEvent(state.classVoteType.voteType, classVote)) }
                .onFailure {
                    _uiState.update { reduce(it, ClassVoteMutation.RequestFailed) }
                    sendEvent(ClassVoteUiEvent.ShowActionFailedToast)
                }
        }
    }

    private suspend fun submitVoteRequest(voteType: VoteType, optionId: Long): Result<Unit> =
        when (voteType) {
            VoteType.PRE -> submitClassPreVoteUseCase(classId, optionId)
            VoteType.POST -> submitClassPostVoteUseCase(classId, optionId)
        }

    private fun nextEvent(voteType: VoteType, classVote: ClassVoteUiModel): ClassVoteUiEvent =
        when (voteType) {
            VoteType.PRE -> {
                if (classVote.isAiBattle) {
                    ClassVoteUiEvent.NavigateToClassDebate(classId)
                } else {
                    ClassVoteUiEvent.NavigateToScenario(
                        battleId = classVote.battleId,
                        classId = classId
                    )
                }
            }

            VoteType.POST -> {
                ClassVoteUiEvent.NavigateToPerspective(
                    battleId = classVote.battleId,
                    classId = classId
                )
            }
        }

    private fun showResult(state: ClassVoteUiState) {
        val classVote = state.classVote ?: return

        val event = ClassVoteUiEvent.NavigateToPerspective(
            battleId = classVote.battleId,
            classId = classId
        )
        sendEvent(event)
    }
}