package com.picke.presentation.ui.classroom.classshare

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.picke.domain.feature.classroom.usecase.GetClassBattleUseCase
import com.picke.domain.feature.classroom.usecase.GetClassDetailUseCase
import com.picke.presentation.navigation.AppRoute
import com.picke.presentation.share.ContentSharer
import com.picke.presentation.ui.classroom.classshare.model.ClassShareMutation
import com.picke.presentation.ui.classroom.classshare.model.ClassShareUiAction
import com.picke.presentation.ui.classroom.classshare.model.ClassShareUiEvent
import com.picke.presentation.ui.classroom.classshare.model.ClassShareUiState
import com.picke.presentation.ui.classroom.classshare.model.toUiModel
import com.picke.presentation.ui.classroom.model.ClassBattleType
import com.picke.presentation.ui.classroom.model.toUiModel
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ClassShareViewModel(
    savedStateHandle: SavedStateHandle,
    private val contentSharer: ContentSharer,
    private val getClassDetailUseCase: GetClassDetailUseCase,
    private val getClassBattleUseCase: GetClassBattleUseCase
) : ViewModel() {

    private val classId: Long = savedStateHandle.toRoute<AppRoute.ClassShare>().classId

    private val _uiState = MutableStateFlow(ClassShareUiState())
    val uiState: StateFlow<ClassShareUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<ClassShareUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<ClassShareUiEvent> = _uiEvent.receiveAsFlow()

    init {
        fetchClassShare()
    }

    fun onAction(action: ClassShareUiAction) {
        when (action) {
            ClassShareUiAction.BackClick -> sendEvent(ClassShareUiEvent.NavigateBack)

            is ClassShareUiAction.ShareCodeClick -> {
                shareCode(title = action.title, text = action.text)
            }

            ClassShareUiAction.CopyCodeClick -> copyCode()

            ClassShareUiAction.GoToClassClick -> sendEvent(ClassShareUiEvent.NavigateToMyClass)
        }
    }

    private fun sendEvent(event: ClassShareUiEvent) {
        _uiEvent.trySend(event)
    }

    private fun fetchClassShare() {
        viewModelScope.launch {
            val classDetailDeferred = async { getClassDetailUseCase(classId) }
            val classBattleDeferred = async { getClassBattleUseCase(classId) }
            val classDetail = classDetailDeferred.await().getOrNull()
            val classBattle = classBattleDeferred.await().getOrNull()

            if (classDetail == null || classBattle == null) {
                _uiState.update { reduce(it, ClassShareMutation.ClassShareLoadFailed) }
                sendEvent(ClassShareUiEvent.ShowLoadFailedToast)
                return@launch
            }

            val battleType = ClassBattleType.from(classDetail.battleType)
            val mutation = ClassShareMutation.ClassShareLoaded(
                classInfo = classDetail.toUiModel(),
                battle = classBattle.toUiModel(battleType)
            )
            _uiState.update { reduce(it, mutation) }
        }
    }

    private fun shareCode(title: String, text: String) {
        viewModelScope.launch(start = CoroutineStart.UNDISPATCHED) {
            if (contentSharer.shareText(title = title, text = text)) return@launch

            copyText(text = text, copiedEvent = ClassShareUiEvent.ShowInviteCopiedToast)
        }
    }

    private fun copyCode() {
        val code = _uiState.value.classInfo?.code ?: return

        viewModelScope.launch(start = CoroutineStart.UNDISPATCHED) {
            copyText(text = code, copiedEvent = ClassShareUiEvent.ShowCodeCopiedToast)
        }
    }

    private suspend fun copyText(text: String, copiedEvent: ClassShareUiEvent) {
        val isCopied = contentSharer.copyText(text)
        val event = if (isCopied) copiedEvent else ClassShareUiEvent.ShowActionFailedToast
        sendEvent(event)
    }
}