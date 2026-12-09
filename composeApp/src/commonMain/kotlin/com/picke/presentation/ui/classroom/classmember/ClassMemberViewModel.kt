package com.picke.presentation.ui.classroom.classmember

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.picke.domain.common.exception.ApiErrorException
import com.picke.domain.feature.classroom.usecase.GetClassDetailUseCase
import com.picke.domain.feature.classroom.usecase.GetClassMembersUseCase
import com.picke.domain.feature.classroom.usecase.RemoveMemberUseCase
import com.picke.domain.feature.classroom.usecase.UpdateMyDisplayNameUseCase
import com.picke.presentation.navigation.AppRoute
import com.picke.presentation.ui.classroom.ClassChangeBus
import com.picke.presentation.ui.classroom.classmember.model.ClassMemberMutation
import com.picke.presentation.ui.classroom.classmember.model.ClassMemberUiAction
import com.picke.presentation.ui.classroom.classmember.model.ClassMemberUiEvent
import com.picke.presentation.ui.classroom.classmember.model.ClassMemberUiState
import com.picke.presentation.ui.classroom.classmember.model.toUiModel
import com.picke.presentation.ui.classroom.model.ClassChange
import com.picke.presentation.ui.classroom.model.ClassErrorCode
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ClassMemberViewModel(
    savedStateHandle: SavedStateHandle,
    private val getClassDetailUseCase: GetClassDetailUseCase,
    private val getClassMembersUseCase: GetClassMembersUseCase,
    private val updateMyDisplayNameUseCase: UpdateMyDisplayNameUseCase,
    private val removeMemberUseCase: RemoveMemberUseCase,
    private val classChangeBus: ClassChangeBus
) : ViewModel() {

    private val classId: Long = savedStateHandle.toRoute<AppRoute.ClassMember>().classId

    private val _uiState = MutableStateFlow(ClassMemberUiState())
    val uiState: StateFlow<ClassMemberUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<ClassMemberUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<ClassMemberUiEvent> = _uiEvent.receiveAsFlow()

    init {
        fetchMembers()
    }

    fun onAction(action: ClassMemberUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(state: ClassMemberUiState, action: ClassMemberUiAction) {
        when (action) {
            is ClassMemberUiAction.StateOnly -> Unit

            ClassMemberUiAction.BackClick -> sendEvent(ClassMemberUiEvent.NavigateBack)

            ClassMemberUiAction.NameConfirm -> updateMyName(state)

            ClassMemberUiAction.RemoveConfirm -> removeMember(state)
        }
    }

    private fun sendEvent(event: ClassMemberUiEvent) {
        _uiEvent.trySend(event)
    }

    private fun fetchMembers() {
        viewModelScope.launch {
            val classDetailDeferred = async { getClassDetailUseCase(classId) }
            val membersDeferred = async { getClassMembersUseCase(classId) }
            val classDetail = classDetailDeferred.await().getOrNull()
            val members = membersDeferred.await().getOrNull()

            if (classDetail == null || members == null) {
                _uiState.update { reduce(it, ClassMemberMutation.MembersLoadFailed) }
                sendEvent(ClassMemberUiEvent.ShowLoadFailedToast)
                return@launch
            }

            val mutation = ClassMemberMutation.MembersLoaded(
                capacity = classDetail.capacity,
                members = members.map { it.toUiModel() }
            )
            _uiState.update { reduce(it, mutation) }
        }
    }

    private fun updateMyName(state: ClassMemberUiState) {
        if (!state.isNameConfirmEnabled) return

        viewModelScope.launch {
            updateMyDisplayNameUseCase(classId, state.editingName.trim())
                .onSuccess { member ->
                    val mutation = ClassMemberMutation.MyNameUpdated(member.displayName)
                    _uiState.update { reduce(it, mutation) }
                }
                .onFailure { exception ->
                    _uiState.update { reduce(it, ClassMemberMutation.RequestFailed) }
                    sendEvent(exception.toNameUpdateFailedEvent())
                }
        }
    }

    private fun removeMember(state: ClassMemberUiState) {
        if (state.isRequesting) return
        val memberId = state.removingMember?.memberId ?: return

        viewModelScope.launch {
            removeMemberUseCase(classId, memberId)
                .onSuccess {
                    _uiState.update { reduce(it, ClassMemberMutation.MemberRemoved(memberId)) }
                    classChangeBus.send(ClassChange.MemberRemoved(classId))
                }
                .onFailure {
                    _uiState.update { reduce(it, ClassMemberMutation.RequestFailed) }
                    sendEvent(ClassMemberUiEvent.ShowActionFailedToast)
                }
        }
    }

    private fun Throwable.toNameUpdateFailedEvent(): ClassMemberUiEvent =
        when ((this as? ApiErrorException)?.code) {
            ClassErrorCode.CLASS_409_NAME -> ClassMemberUiEvent.ShowNameDuplicatedToast

            else -> ClassMemberUiEvent.ShowActionFailedToast
        }
}