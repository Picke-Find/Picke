package com.picke.presentation.ui.classroom.classedit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.picke.domain.common.exception.ApiErrorException
import com.picke.domain.feature.classroom.usecase.GetClassBattleUseCase
import com.picke.domain.feature.classroom.usecase.GetClassDetailUseCase
import com.picke.domain.feature.classroom.usecase.UpdateClassUseCase
import com.picke.presentation.navigation.AppRoute
import com.picke.presentation.ui.classroom.ClassChangeBus
import com.picke.presentation.ui.classroom.classedit.model.ClassEditMutation
import com.picke.presentation.ui.classroom.classedit.model.ClassEditUiAction
import com.picke.presentation.ui.classroom.classedit.model.ClassEditUiEvent
import com.picke.presentation.ui.classroom.classedit.model.ClassEditUiState
import com.picke.presentation.ui.classroom.model.ClassBattleType
import com.picke.presentation.ui.classroom.model.ClassChange
import com.picke.presentation.ui.classroom.model.ClassErrorCode
import com.picke.presentation.ui.classroom.model.toUiModel
import com.picke.presentation.util.formatServerLocalDateTime
import com.picke.presentation.util.parseServerLocalDateTime
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ClassEditViewModel(
    savedStateHandle: SavedStateHandle,
    private val getClassDetailUseCase: GetClassDetailUseCase,
    private val getClassBattleUseCase: GetClassBattleUseCase,
    private val updateClassUseCase: UpdateClassUseCase,
    private val classChangeBus: ClassChangeBus
) : ViewModel() {

    private val classId: Long = savedStateHandle.toRoute<AppRoute.ClassEdit>().classId

    private val _uiState = MutableStateFlow(ClassEditUiState())
    val uiState: StateFlow<ClassEditUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<ClassEditUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<ClassEditUiEvent> = _uiEvent.receiveAsFlow()

    init {
        fetchClass()
    }

    fun onAction(action: ClassEditUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(state: ClassEditUiState, action: ClassEditUiAction) {
        when (action) {
            is ClassEditUiAction.StateOnly -> Unit

            ClassEditUiAction.BackClick -> sendEvent(ClassEditUiEvent.NavigateBack)

            ClassEditUiAction.SaveClick -> updateClass(state)
        }
    }

    private fun sendEvent(event: ClassEditUiEvent) {
        _uiEvent.trySend(event)
    }

    private fun fetchClass() {
        viewModelScope.launch {
            val classDetailDeferred = async { getClassDetailUseCase(classId) }
            val classBattleDeferred = async { getClassBattleUseCase(classId) }
            val classDetail = classDetailDeferred.await().getOrNull()
            val classBattle = classBattleDeferred.await().getOrNull()

            if (classDetail == null || classBattle == null) {
                _uiState.update { reduce(it, ClassEditMutation.ClassLoadFailed) }
                sendEvent(ClassEditUiEvent.ShowLoadFailedToast)
                return@launch
            }

            val battleType = ClassBattleType.from(classDetail.battleType)
            val mutation = ClassEditMutation.ClassLoaded(
                className = classDetail.name,
                deadline = parseServerLocalDateTime(classDetail.deadline ?: classDetail.closeAt),
                ticketEndDate = parseServerLocalDateTime(classDetail.ticketExpiresAt)?.date,
                battle = classBattle.toUiModel(battleType)
            )
            _uiState.update { reduce(it, mutation) }
        }
    }

    private fun updateClass(state: ClassEditUiState) {
        if (!state.isSaveEnabled) return

        val deadline = state.deadline
        val originalDeadline = state.originalDeadline
        val ticketEndDate = state.ticketEndDate
        val isNotExtended =
            deadline != null && originalDeadline != null && deadline <= originalDeadline
        val isAfterTicketEnd =
            deadline != null && ticketEndDate != null && deadline.date > ticketEndDate
        val isClassNameInvalid = state.className.isBlank()
        val isDeadlineOutOfRange = state.isDeadlineChanged && (isNotExtended || isAfterTicketEnd)

        if (isClassNameInvalid || isDeadlineOutOfRange) {
            val mutation = ClassEditMutation.SettingInvalid(
                isClassNameInvalid = isClassNameInvalid,
                isDeadlineOutOfRange = isDeadlineOutOfRange
            )
            _uiState.update { reduce(it, mutation) }
            return
        }

        val changedDeadline = if (state.isDeadlineChanged) deadline else null

        viewModelScope.launch {
            updateClassUseCase(
                classId = classId,
                name = state.className.trim(),
                deadline = changedDeadline?.let(::formatServerLocalDateTime)
            ).onSuccess { classDetail ->
                val change = ClassChange.Updated(
                    classId = classId,
                    title = classDetail.name,
                    deadline = parseServerLocalDateTime(classDetail.closeAt)
                )
                classChangeBus.send(change)
                sendEvent(ClassEditUiEvent.NavigateBack)
            }.onFailure { exception ->
                _uiState.update { reduce(it, exception.toUpdateFailedMutation()) }
                exception.toUpdateFailedEvent()?.let(::sendEvent)
            }
        }
    }

    private fun Throwable.toUpdateFailedMutation(): ClassEditMutation =
        when ((this as? ApiErrorException)?.code) {
            ClassErrorCode.CLASS_400_DEADLINE, ClassErrorCode.CLASS_400_DEADLINE_EXT -> {
                ClassEditMutation.SettingInvalid(
                    isClassNameInvalid = false,
                    isDeadlineOutOfRange = true
                )
            }

            else -> ClassEditMutation.RequestFailed
        }

    private fun Throwable.toUpdateFailedEvent(): ClassEditUiEvent? =
        when ((this as? ApiErrorException)?.code) {
            ClassErrorCode.CLASS_400_DEADLINE, ClassErrorCode.CLASS_400_DEADLINE_EXT -> null
            ClassErrorCode.CLASS_409_CLOSED -> ClassEditUiEvent.ShowClassClosedToast
            else -> ClassEditUiEvent.ShowActionFailedToast
        }
}