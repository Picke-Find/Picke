package com.picke.presentation.ui.classroom.classdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.picke.domain.feature.classroom.model.ClassBattleDetailBoard
import com.picke.domain.feature.classroom.usecase.DeleteClassUseCase
import com.picke.domain.feature.classroom.usecase.GetClassBattleUseCase
import com.picke.domain.feature.classroom.usecase.GetClassDetailUseCase
import com.picke.domain.feature.classroom.usecase.LeaveClassUseCase
import com.picke.presentation.navigation.AppRoute
import com.picke.presentation.ui.classroom.ClassChangeBus
import com.picke.presentation.ui.classroom.classdetail.model.ClassDetailMutation
import com.picke.presentation.ui.classroom.classdetail.model.ClassDetailUiAction
import com.picke.presentation.ui.classroom.classdetail.model.ClassDetailUiEvent
import com.picke.presentation.ui.classroom.classdetail.model.ClassDetailUiState
import com.picke.presentation.ui.classroom.classdetail.model.toUiModel
import com.picke.presentation.ui.classroom.model.ClassBattleStep
import com.picke.presentation.ui.classroom.model.ClassBattleType
import com.picke.presentation.ui.classroom.model.ClassBattleUiModel
import com.picke.presentation.ui.classroom.model.ClassChange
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
    private val getClassBattleUseCase: GetClassBattleUseCase,
    private val deleteClassUseCase: DeleteClassUseCase,
    private val leaveClassUseCase: LeaveClassUseCase,
    private val classChangeBus: ClassChangeBus
) : ViewModel() {

    private val classId: Long = savedStateHandle.toRoute<AppRoute.ClassDetail>().classId

    private val _uiState = MutableStateFlow(ClassDetailUiState())
    val uiState: StateFlow<ClassDetailUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<ClassDetailUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<ClassDetailUiEvent> = _uiEvent.receiveAsFlow()

    init {
        fetchClassDetail()
        observeClassChanges()
    }

    fun onAction(action: ClassDetailUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(state: ClassDetailUiState, action: ClassDetailUiAction) {
        when (action) {
            is ClassDetailUiAction.StateOnly -> Unit

            ClassDetailUiAction.BackClick -> sendEvent(ClassDetailUiEvent.NavigateBack)

            ClassDetailUiAction.MemberClick -> {
                sendEvent(ClassDetailUiEvent.NavigateToClassMember(classId))
            }

            ClassDetailUiAction.DeadlineEditClick, ClassDetailUiAction.ManageEditClick -> {
                navigateToClassEdit(state)
            }

            ClassDetailUiAction.BattleClick -> startBattle(state)

            ClassDetailUiAction.ResultClick -> {
                sendEvent(ClassDetailUiEvent.NavigateToClassResult(classId))
            }

            ClassDetailUiAction.ManageShareCodeClick -> {
                sendEvent(ClassDetailUiEvent.NavigateToClassShare(classId))
            }

            ClassDetailUiAction.DeleteConfirm -> deleteClass(state)

            ClassDetailUiAction.LeaveConfirm -> leaveClass(state)
        }
    }

    private fun sendEvent(event: ClassDetailUiEvent) {
        _uiEvent.trySend(event)
    }

    private fun navigateToClassEdit(state: ClassDetailUiState) {
        val classInfo = state.classInfo ?: return

        if (classInfo.isInProgress) {
            sendEvent(ClassDetailUiEvent.NavigateToClassEdit(classId))
        } else {
            sendEvent(ClassDetailUiEvent.ShowClassClosedToast)
        }
    }

    private fun observeClassChanges() {
        viewModelScope.launch {
            classChangeBus.changes.collect { change ->
                if (change.classId != classId) return@collect

                when (change) {
                    is ClassChange.Deleted, is ClassChange.Left -> Unit

                    is ClassChange.MemberRemoved -> {
                        _uiState.update { reduce(it, ClassDetailMutation.MemberRemoved) }
                    }

                    is ClassChange.Updated -> {
                        val mutation = ClassDetailMutation.ClassUpdated(
                            title = change.title,
                            deadline = change.deadline
                        )
                        _uiState.update { reduce(it, mutation) }
                    }
                }
            }
        }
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

    private fun startBattle(state: ClassDetailUiState) {
        if (!state.isBattleClickEnabled) return

        val battle = state.battle ?: return

        viewModelScope.launch {
            getClassBattleUseCase(classId)
                .onSuccess { classBattle ->
                    _uiState.update { reduce(it, ClassDetailMutation.BattleStepLoaded) }
                    sendEvent(battleEvent(classBattle, battle))
                }
                .onFailure {
                    _uiState.update { reduce(it, ClassDetailMutation.RequestFailed) }
                    sendEvent(ClassDetailUiEvent.ShowLoadFailedToast)
                }
        }
    }

    private fun battleEvent(
        classBattle: ClassBattleDetailBoard,
        battle: ClassBattleUiModel
    ): ClassDetailUiEvent {
        val step = ClassBattleStep.from(classBattle.battle.currentStep)
        return when {
            classBattle.closed && step == ClassBattleStep.COMPLETED -> {
                ClassDetailUiEvent.NavigateToClassPerspective(
                    battleId = battle.battleId,
                    classId = classId
                )
            }

            classBattle.closed -> ClassDetailUiEvent.ShowBattleClosedToast

            !classBattle.canParticipate -> ClassDetailUiEvent.ShowNotParticipatingToast

            else -> battleStepEvent(step, battle)
        }
    }

    private fun battleStepEvent(
        step: ClassBattleStep,
        battle: ClassBattleUiModel
    ): ClassDetailUiEvent = when (step) {
        ClassBattleStep.NONE -> ClassDetailUiEvent.NavigateToClassPreVote(classId)

        ClassBattleStep.PRE_VOTE, ClassBattleStep.TTS_LISTENING -> {
            if (battle.isAiQuestion) {
                ClassDetailUiEvent.NavigateToClassDebate(classId)
            } else {
                ClassDetailUiEvent.NavigateToScenario(battleId = battle.battleId, classId = classId)
            }
        }

        ClassBattleStep.POST_VOTE -> ClassDetailUiEvent.NavigateToClassPostVote(classId)

        ClassBattleStep.COMPLETED -> ClassDetailUiEvent.NavigateToClassVoteResult(classId)
    }

    private fun deleteClass(state: ClassDetailUiState) {
        if (state.isRequesting) return

        viewModelScope.launch {
            deleteClassUseCase(classId)
                .onSuccess {
                    classChangeBus.send(ClassChange.Deleted(classId))
                    sendEvent(ClassDetailUiEvent.NavigateBack)
                }
                .onFailure {
                    _uiState.update { reduce(it, ClassDetailMutation.RequestFailed) }
                    sendEvent(ClassDetailUiEvent.ShowActionFailedToast)
                }
        }
    }

    private fun leaveClass(state: ClassDetailUiState) {
        if (state.isRequesting) return

        viewModelScope.launch {
            leaveClassUseCase(classId)
                .onSuccess {
                    classChangeBus.send(ClassChange.Left(classId))
                    sendEvent(ClassDetailUiEvent.NavigateBack)
                }
                .onFailure {
                    _uiState.update { reduce(it, ClassDetailMutation.RequestFailed) }
                    sendEvent(ClassDetailUiEvent.ShowActionFailedToast)
                }
        }
    }
}