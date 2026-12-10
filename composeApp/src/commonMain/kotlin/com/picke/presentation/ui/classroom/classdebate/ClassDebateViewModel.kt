package com.picke.presentation.ui.classroom.classdebate

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.picke.domain.common.exception.ApiErrorException
import com.picke.domain.feature.classroom.model.ClassDebateBoard
import com.picke.domain.feature.classroom.usecase.GetClassBattleUseCase
import com.picke.domain.feature.classroom.usecase.GetClassDebateUseCase
import com.picke.domain.feature.classroom.usecase.RetryClassDebateUseCase
import com.picke.domain.feature.classroom.usecase.StartClassDebateUseCase
import com.picke.domain.feature.classroom.usecase.SubmitClassDebateReplyUseCase
import com.picke.presentation.navigation.AppRoute
import com.picke.presentation.ui.classroom.classdebate.model.ClassDebateMutation
import com.picke.presentation.ui.classroom.classdebate.model.ClassDebateFailedReply
import com.picke.presentation.ui.classroom.classdebate.model.ClassDebateUiAction
import com.picke.presentation.ui.classroom.classdebate.model.ClassDebateUiEvent
import com.picke.presentation.ui.classroom.classdebate.model.ClassDebateUiState
import com.picke.presentation.ui.classroom.classdebate.model.toUiModel
import com.picke.presentation.ui.classroom.model.ClassErrorCode
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.uuid.Uuid

class ClassDebateViewModel(
    savedStateHandle: SavedStateHandle,
    private val getClassBattleUseCase: GetClassBattleUseCase,
    private val getClassDebateUseCase: GetClassDebateUseCase,
    private val startClassDebateUseCase: StartClassDebateUseCase,
    private val submitClassDebateReplyUseCase: SubmitClassDebateReplyUseCase,
    private val retryClassDebateUseCase: RetryClassDebateUseCase
) : ViewModel() {

    private val classId: Long = savedStateHandle.toRoute<AppRoute.ClassDebate>().classId

    private val _uiState = MutableStateFlow(ClassDebateUiState())
    val uiState: StateFlow<ClassDebateUiState> = _uiState.asStateFlow()

    val inputFieldState = TextFieldState()

    private val _uiEvent = Channel<ClassDebateUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<ClassDebateUiEvent> = _uiEvent.receiveAsFlow()

    init {
        fetchDebate()
    }

    fun onAction(action: ClassDebateUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(state: ClassDebateUiState, action: ClassDebateUiAction) {
        when (action) {
            is ClassDebateUiAction.StateOnly -> Unit

            ClassDebateUiAction.BackClick -> sendEvent(ClassDebateUiEvent.NavigateBack)

            ClassDebateUiAction.RetryClick -> retryDebate(state)

            is ClassDebateUiAction.SendClick -> submitReply(state, action.content)

            ClassDebateUiAction.FinalVoteClick,
            ClassDebateUiAction.FinalVoteConfirm -> {
                sendEvent(ClassDebateUiEvent.NavigateToClassPostVote(classId))
            }
        }
    }

    private fun sendEvent(event: ClassDebateUiEvent) {
        _uiEvent.trySend(event)
    }

    private fun fetchDebate() {
        viewModelScope.launch {
            val classBattle = getClassBattleUseCase(classId).getOrElse {
                failDebateLoad()
                return@launch
            }
            val debate = loadDebate(classBattle.canParticipate).getOrElse {
                failDebateLoad()
                return@launch
            }
            val mutation = ClassDebateMutation.DebateLoaded(
                battleTitle = classBattle.battle.battleInfo.title,
                debate = debate.toUiModel()
            )
            _uiState.update { reduce(it, mutation) }
        }
    }

    private suspend fun loadDebate(canParticipate: Boolean): Result<ClassDebateBoard> =
        if (canParticipate) startClassDebateUseCase(classId) else getClassDebateUseCase(classId)

    private fun failDebateLoad() {
        _uiState.update { reduce(it, ClassDebateMutation.DebateLoadFailed) }
        sendEvent(ClassDebateUiEvent.ShowLoadFailedToast)
    }

    private fun retryDebate(state: ClassDebateUiState) {
        if (!state.isRetryVisible) return

        viewModelScope.launch {
            retryClassDebateUseCase(classId)
                .onSuccess { debate ->
                    val mutation = ClassDebateMutation.DebateRetried(debate.toUiModel())
                    _uiState.update { reduce(it, mutation) }
                }
                .onFailure {
                    _uiState.update { reduce(it, ClassDebateMutation.RequestFailed) }
                    sendEvent(ClassDebateUiEvent.ShowActionFailedToast)
                }
        }
    }

    private fun submitReply(state: ClassDebateUiState, content: String) {
        if (!state.isReplySendable(content)) return
        val round = state.debate?.round ?: return

        val retryRequestKey = state.failedReply?.takeIf { it.content == content }?.requestKey
        val requestKey = retryRequestKey ?: Uuid.random().toString()

        viewModelScope.launch {
            submitClassDebateReplyUseCase(
                classId = classId,
                roundIndex = round,
                content = content,
                requestKey = requestKey
            ).onSuccess { debate ->
                inputFieldState.clearText()
                val mutation = ClassDebateMutation.ReplySubmitted(debate.toUiModel())
                _uiState.update { reduce(it, mutation) }
            }.onFailure { exception ->
                val rejectionMessage = replyRejectionMessage(exception)
                if (rejectionMessage != null) {
                    val mutation = ClassDebateMutation.ReplyRejected(rejectionMessage)
                    _uiState.update { reduce(it, mutation) }
                    return@onFailure
                }
                val failedReply =
                    ClassDebateFailedReply(content = content, requestKey = requestKey)
                _uiState.update { reduce(it, ClassDebateMutation.ReplyFailed(failedReply)) }
                sendEvent(ClassDebateUiEvent.ShowActionFailedToast)
            }
        }
    }

    private fun replyRejectionMessage(exception: Throwable): String? {
        val apiError = exception as? ApiErrorException ?: return null

        return when (apiError.code) {
            ClassErrorCode.CLASS_400_DEBATE_BLOCKED,
            ClassErrorCode.CLASS_400_DEBATE_INJECTION,
            ClassErrorCode.CLASS_400_DEBATE_MEANINGLESS,
            ClassErrorCode.CLASS_400_DEBATE_PERSONAL_INFO -> apiError.message

            else -> null
        }
    }
}