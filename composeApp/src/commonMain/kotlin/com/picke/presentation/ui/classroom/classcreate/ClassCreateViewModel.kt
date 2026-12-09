package com.picke.presentation.ui.classroom.classcreate

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.picke.domain.common.exception.ApiErrorException
import com.picke.domain.feature.classroom.model.ClassTopicDraftBoard
import com.picke.domain.feature.classroom.usecase.CreateClassTopicDraftUseCase
import com.picke.domain.feature.classroom.usecase.CreateClassUseCase
import com.picke.domain.feature.classroom.usecase.GetClassBattleRecommendationsUseCase
import com.picke.domain.feature.classroom.usecase.GetMyClassTicketUseCase
import com.picke.domain.feature.classroom.usecase.SelectClassTopicCandidateUseCase
import com.picke.domain.feature.classroom.usecase.SuggestClassTopicsUseCase
import com.picke.presentation.ui.classroom.classcreate.model.ClassCreateDialog
import com.picke.presentation.ui.classroom.classcreate.model.ClassCreateMethod
import com.picke.presentation.ui.classroom.classcreate.model.ClassCreateMutation
import com.picke.presentation.ui.classroom.classcreate.model.ClassCreateSettingUiState
import com.picke.presentation.ui.classroom.classcreate.model.ClassCreateStep
import com.picke.presentation.ui.classroom.classcreate.model.ClassCreateUiAction
import com.picke.presentation.ui.classroom.classcreate.model.ClassCreateUiEvent
import com.picke.presentation.ui.classroom.classcreate.model.ClassCreateUiState
import com.picke.presentation.ui.classroom.classcreate.model.ClassTopicSuggestStatus
import com.picke.presentation.ui.classroom.model.ClassErrorCode
import com.picke.presentation.ui.classroom.model.toUiModel
import com.picke.presentation.util.formatServerLocalDateTime
import com.picke.presentation.util.parseServerLocalDateTime
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

class ClassCreateViewModel(
    private val getMyClassTicketUseCase: GetMyClassTicketUseCase,
    private val getClassBattleRecommendationsUseCase: GetClassBattleRecommendationsUseCase,
    private val createClassTopicDraftUseCase: CreateClassTopicDraftUseCase,
    private val suggestClassTopicsUseCase: SuggestClassTopicsUseCase,
    private val selectClassTopicCandidateUseCase: SelectClassTopicCandidateUseCase,
    private val createClassUseCase: CreateClassUseCase
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(ClassCreateUiState(setting = ClassCreateSettingUiState(deadline = currentMinute())))
    val uiState: StateFlow<ClassCreateUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<ClassCreateUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<ClassCreateUiEvent> = _uiEvent.receiveAsFlow()

    init {
        fetchTicketEndDate()
    }

    fun onAction(action: ClassCreateUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(state: ClassCreateUiState, action: ClassCreateUiAction) {
        when (action) {
            is ClassCreateUiAction.StateOnly -> Unit

            ClassCreateUiAction.BackClick -> navigateBack(state)

            ClassCreateUiAction.NextClick -> submitStep(state)

            is ClassCreateUiAction.BattlePreviewClick -> {
                sendEvent(ClassCreateUiEvent.NavigateToBattlePreview(action.battleId))
            }

            is ClassCreateUiAction.DeadlineToggle -> toggleDeadline(action.isEnabled)
        }
    }

    private fun sendEvent(event: ClassCreateUiEvent) {
        _uiEvent.trySend(event)
    }

    private fun navigateBack(state: ClassCreateUiState) {
        if (state.previousStep != null) return

        sendEvent(ClassCreateUiEvent.NavigateBack)
    }

    private fun submitStep(state: ClassCreateUiState) {
        if (!state.isNextEnabled) return

        when (state.nextStep) {
            ClassCreateStep.SELECTION -> requestBattles(state)
            null -> createClass(state)
            else -> Unit
        }
    }

    private fun fetchTicketEndDate() {
        viewModelScope.launch {
            getMyClassTicketUseCase()
                .onSuccess { ticket ->
                    val ticketEndDate = ticket?.let { parseServerLocalDateTime(it.expiresAt) }?.date
                    val mutation = ClassCreateMutation.TicketEndDateLoaded(ticketEndDate)
                    _uiState.update { reduce(it, mutation) }
                }
                .onFailure { sendEvent(ClassCreateUiEvent.ShowLoadFailedToast) }
        }
    }

    private fun toggleDeadline(isEnabled: Boolean) {
        if (!isEnabled) return

        resetDeadline()
    }

    private fun resetDeadline() {
        _uiState.update { reduce(it, ClassCreateMutation.DeadlineReset(currentMinute())) }
    }

    private fun requestBattles(state: ClassCreateUiState) {
        when (state.method) {
            ClassCreateMethod.CONTENT -> fetchRecommendedBattles(state)
            ClassCreateMethod.AI_TOPIC -> createTopicDraft(state)
        }
    }

    private fun fetchRecommendedBattles(state: ClassCreateUiState) {
        val condition = state.condition

        viewModelScope.launch {
            getClassBattleRecommendationsUseCase(
                difficulty = condition.selectedLevel.apiValue,
                categories = condition.selectedCategories.map { it.apiValue },
                keyword = condition.topic.trim().ifBlank { null }
            ).onSuccess { recommendations ->
                val battles = recommendations.map { it.toUiModel() }
                _uiState.update { reduce(it, ClassCreateMutation.BattlesLoaded(battles)) }
            }.onFailure {
                val mutation =
                    ClassCreateMutation.RequestFailed(ClassCreateDialog.BATTLE_SEARCH_FAILED)
                _uiState.update { reduce(it, mutation) }
            }
        }
    }

    private fun createTopicDraft(state: ClassCreateUiState) {
        val condition = state.condition

        viewModelScope.launch {
            createClassTopicDraftUseCase(
                topicSeed = condition.topic.trim(),
                difficulty = condition.selectedLevel.apiValue,
                categories = condition.selectedCategories.map { it.apiValue }
            ).onSuccess { draft ->
                val mutation = ClassCreateMutation.TopicDraftCreated(draft.draftId)
                _uiState.update { reduce(it, mutation) }
                suggestTopics(draft.draftId)
            }.onFailure { exception ->
                failTopicRequest(exception)
            }
        }
    }

    private suspend fun suggestTopics(draftId: Long) {
        suggestClassTopicsUseCase(draftId)
            .onSuccess { draft ->
                _uiState.update { reduce(it, draft.toSuggestedMutation()) }
            }
            .onFailure { exception ->
                failTopicRequest(exception)
            }
    }

    private fun failTopicRequest(exception: Throwable) {
        val mutation = exception.toTopicFailedMutation()
        _uiState.update { reduce(it, mutation) }

        if (mutation != ClassCreateMutation.TopicSuggestLimitReached) return

        sendEvent(ClassCreateUiEvent.ShowTopicSuggestLimitToast)
    }

    private fun createClass(state: ClassCreateUiState) {
        val setting = state.setting
        val deadline = if (setting.isDeadlineEnabled) setting.deadline else null
        val ticketEndDate = setting.ticketEndDate
        val isDeadlinePassed = deadline != null && deadline < currentMinute()
        val isAfterTicketEnd =
            deadline != null && ticketEndDate != null && deadline.date > ticketEndDate
        val isClassNameInvalid = setting.className.isBlank()
        val isDeadlineOutOfRange = isDeadlinePassed || isAfterTicketEnd

        if (isClassNameInvalid || isDeadlineOutOfRange) {
            val mutation = ClassCreateMutation.SettingInvalid(
                isClassNameInvalid = isClassNameInvalid,
                isDeadlineOutOfRange = isDeadlineOutOfRange
            )
            _uiState.update { reduce(it, mutation) }
            return
        }

        viewModelScope.launch {
            when (state.method) {
                ClassCreateMethod.CONTENT -> {
                    requestCreateClass(
                        setting = setting,
                        deadline = deadline,
                        battleId = state.selection.selectedBattle?.battleId,
                        topicVersionId = null
                    )
                }

                ClassCreateMethod.AI_TOPIC -> createClassWithTopic(state, deadline)
            }
        }
    }

    private suspend fun createClassWithTopic(state: ClassCreateUiState, deadline: LocalDateTime?) {
        val selection = state.selection
        val draftId = selection.topicDraftId
        val candidateId = selection.selectedBattle?.candidateId

        if (draftId == null || candidateId == null) {
            val mutation =
                ClassCreateMutation.RequestFailed(ClassCreateDialog.CLASS_CREATION_FAILED)
            _uiState.update { reduce(it, mutation) }
            return
        }

        selectClassTopicCandidateUseCase(
            draftId = draftId,
            batchNo = selection.topicBatchNo,
            candidateId = candidateId
        ).onSuccess { topicVersion ->
            requestCreateClass(
                setting = state.setting,
                deadline = deadline,
                battleId = null,
                topicVersionId = topicVersion.topicVersionId
            )
        }.onFailure { exception ->
            _uiState.update { reduce(it, exception.toCreateFailedMutation()) }
        }
    }

    private suspend fun requestCreateClass(
        setting: ClassCreateSettingUiState,
        deadline: LocalDateTime?,
        battleId: Long?,
        topicVersionId: Long?
    ) {
        createClassUseCase(
            name = setting.className.trim(),
            battleId = battleId,
            topicVersionId = topicVersionId,
            deadline = deadline?.let(::formatServerLocalDateTime),
            commentRequired = setting.isCommentRequired,
            ownerParticipates = setting.isOperatorParticipating
        ).onSuccess { classDetail ->
            sendEvent(ClassCreateUiEvent.NavigateToClassShare(classDetail.classId))
        }.onFailure { exception ->
            _uiState.update { reduce(it, exception.toCreateFailedMutation()) }
        }
    }

    private fun currentMinute(): LocalDateTime {
        val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
        val minuteTime = LocalTime(hour = now.hour, minute = now.minute)
        return LocalDateTime(date = now.date, time = minuteTime)
    }

    private fun ClassTopicDraftBoard.toSuggestedMutation(): ClassCreateMutation =
        when (ClassTopicSuggestStatus.from(suggestStatus)) {
            ClassTopicSuggestStatus.SUCCEEDED -> {
                ClassCreateMutation.TopicsSuggested(
                    batchNo = batchNo,
                    battles = candidates.map { it.toUiModel() }
                )
            }

            ClassTopicSuggestStatus.NEEDS_CLARIFICATION -> {
                ClassCreateMutation.TopicClarificationNeeded(clarificationMessage)
            }

            ClassTopicSuggestStatus.NONE,
            ClassTopicSuggestStatus.GENERATING,
            ClassTopicSuggestStatus.FAILED -> {
                ClassCreateMutation.RequestFailed(ClassCreateDialog.TOPIC_GENERATION_FAILED)
            }
        }

    private fun Throwable.toTopicFailedMutation(): ClassCreateMutation =
        when ((this as? ApiErrorException)?.code) {
            ClassErrorCode.CLASS_409_TOPIC_SUGGEST_LIMIT -> ClassCreateMutation.TopicSuggestLimitReached

            ClassErrorCode.CLASS_409_TOPIC_GENERATING -> {
                ClassCreateMutation.RequestFailed(ClassCreateDialog.TOPIC_GENERATING)
            }

            ClassErrorCode.CLASS_429_TOPIC -> {
                ClassCreateMutation.RequestFailed(ClassCreateDialog.TOPIC_RATE_LIMITED)
            }

            ClassErrorCode.CLASS_403_TICKET -> {
                ClassCreateMutation.RequestFailed(ClassCreateDialog.TICKET_EXPIRED)
            }

            else -> ClassCreateMutation.RequestFailed(ClassCreateDialog.TOPIC_GENERATION_FAILED)
        }

    private fun Throwable.toCreateFailedMutation(): ClassCreateMutation =
        when ((this as? ApiErrorException)?.code) {
            ClassErrorCode.CLASS_400_DEADLINE -> {
                ClassCreateMutation.SettingInvalid(
                    isClassNameInvalid = false,
                    isDeadlineOutOfRange = true
                )
            }

            ClassErrorCode.CLASS_403_TICKET -> {
                ClassCreateMutation.RequestFailed(ClassCreateDialog.TICKET_EXPIRED)
            }

            else -> ClassCreateMutation.RequestFailed(ClassCreateDialog.CLASS_CREATION_FAILED)
        }
}