package com.picke.presentation.ui.perspective

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import androidx.paging.PagingData
import com.picke.domain.common.exception.ApiErrorException
import com.picke.domain.common.model.BattleTarget
import com.picke.domain.feature.classroom.usecase.GetClassDetailUseCase
import com.picke.domain.feature.perspective.usecase.CreatePerspectiveUseCase
import com.picke.domain.feature.perspective.usecase.DeletePerspectiveUseCase
import com.picke.domain.feature.perspective.usecase.GetMyPerspectivesUseCase
import com.picke.domain.feature.perspective.usecase.LoadPerspectivesUseCase
import com.picke.domain.feature.perspective.usecase.ReportPerspectiveResult
import com.picke.domain.feature.perspective.usecase.ReportPerspectiveUseCase
import com.picke.domain.feature.perspective.usecase.TogglePerspectiveLikeUseCase
import com.picke.domain.feature.perspective.usecase.UpdatePerspectiveUseCase
import com.picke.domain.feature.vote.usecase.GetMyVoteHistoryUseCase
import com.picke.domain.feature.vote.usecase.GetVoteStatsUseCase
import com.picke.presentation.navigation.AppRoute
import com.picke.presentation.paging.CursorPagingCache
import com.picke.presentation.paging.toCursorPage
import com.picke.presentation.ui.classroom.model.ClassErrorCode
import com.picke.presentation.ui.perspective.model.PerspectiveBattleUiModel
import com.picke.presentation.ui.perspective.model.PerspectiveChange
import com.picke.presentation.ui.perspective.model.PerspectiveClassSettingUiModel
import com.picke.presentation.ui.perspective.model.PerspectiveDialog
import com.picke.presentation.ui.perspective.model.PerspectiveMutation
import com.picke.presentation.ui.perspective.model.PerspectiveSort
import com.picke.presentation.ui.perspective.model.PerspectiveStatus
import com.picke.presentation.ui.perspective.model.PerspectiveUiAction
import com.picke.presentation.ui.perspective.model.PerspectiveUiEvent
import com.picke.presentation.ui.perspective.model.PerspectiveUiModel
import com.picke.presentation.ui.perspective.model.PerspectiveUiState
import com.picke.presentation.ui.perspective.model.toUiModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PerspectiveViewModel(
    savedStateHandle: SavedStateHandle,
    private val loadPerspectivesUseCase: LoadPerspectivesUseCase,
    private val getMyPerspectivesUseCase: GetMyPerspectivesUseCase,
    private val createPerspectiveUseCase: CreatePerspectiveUseCase,
    private val updatePerspectiveUseCase: UpdatePerspectiveUseCase,
    private val deletePerspectiveUseCase: DeletePerspectiveUseCase,
    private val togglePerspectiveLikeUseCase: TogglePerspectiveLikeUseCase,
    private val reportPerspectiveUseCase: ReportPerspectiveUseCase,
    private val getVoteStatsUseCase: GetVoteStatsUseCase,
    private val getMyVoteHistoryUseCase: GetMyVoteHistoryUseCase,
    private val getClassDetailUseCase: GetClassDetailUseCase,
    private val perspectiveChangeBus: PerspectiveChangeBus
) : ViewModel() {

    private val route = savedStateHandle.toRoute<AppRoute.Perspective>()

    private val target: BattleTarget = if (route.classId != null) {
        BattleTarget.Class(route.classId)
    } else {
        BattleTarget.General(route.battleId)
    }

    private val _uiState = MutableStateFlow(
        PerspectiveUiState(isClassBattle = target is BattleTarget.Class)
    )
    val uiState: StateFlow<PerspectiveUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<PerspectiveUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<PerspectiveUiEvent> = _uiEvent.receiveAsFlow()

    val inputFieldState = TextFieldState()

    private val pagingLists =
        CursorPagingCache(viewModelScope) { (optionId, sort): Pair<Long?, PerspectiveSort>, cursor, size ->
            loadPerspectivesUseCase(
                target = target,
                cursor = cursor,
                size = size,
                optionId = optionId,
                sort = sort.apiValue
            ).map { page -> page.toCursorPage { it.toUiModel() } }
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    val perspectives: Flow<PagingData<PerspectiveUiModel>> = _uiState
        .map { it.selectedOptionId to it.sort }
        .distinctUntilChanged()
        .flatMapLatest { optionAndSort -> pagingLists.get(optionAndSort) }

    init {
        observePerspectiveChanges()
        fetchBattle()
    }

    fun onAction(action: PerspectiveUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(state: PerspectiveUiState, action: PerspectiveUiAction) {
        when (action) {
            is PerspectiveUiAction.StateOnly -> Unit

            PerspectiveUiAction.BackClick -> sendEvent(PerspectiveUiEvent.NavigateBack)

            PerspectiveUiAction.ClassReportClick -> openClassResult(state)

            PerspectiveUiAction.Refresh -> refresh(state)

            is PerspectiveUiAction.PerspectiveClick -> {
                sendEvent(PerspectiveUiEvent.NavigateToComment(action.perspectiveId, route.classId))
            }

            is PerspectiveUiAction.LikeClick -> toggleLike(state, action)

            is PerspectiveUiAction.EditClick -> inputFieldState.setTextAndPlaceCursorAtEnd(action.content)

            is PerspectiveUiAction.SubmitClick -> submitPerspective(state, action.content)

            PerspectiveUiAction.DeleteConfirm -> deletePerspective(state)

            PerspectiveUiAction.ReportConfirm -> reportPerspective(state)

            is PerspectiveUiAction.SubmitRetryConfirm -> submitPerspective(state, action.content)
        }
    }

    private fun sendEvent(event: PerspectiveUiEvent) {
        _uiEvent.trySend(event)
    }

    private fun observePerspectiveChanges() {
        viewModelScope.launch {
            perspectiveChangeBus.changes.collect { change ->
                when (change) {
                    is PerspectiveChange.Updated -> updatePerspective(change.perspective)

                    is PerspectiveChange.Deleted -> removePerspective(change.perspectiveId)
                }
            }
        }
    }

    private fun fetchBattle() {
        viewModelScope.launch {
            val voteStatsDeferred = async { getVoteStatsUseCase(target) }
            val myVoteHistoryDeferred = async { getMyVoteHistoryUseCase(target) }
            val myPerspectivesDeferred = async { getMyPerspectivesUseCase(target) }
            val classSettingDeferred = async { loadClassSetting() }
            val voteStats = voteStatsDeferred.await().getOrNull()
            val myVoteHistory = myVoteHistoryDeferred.await().getOrNull()
            val myPerspectives = myPerspectivesDeferred.await().getOrNull()
            val classSettingResult = classSettingDeferred.await()

            if (voteStats == null || myVoteHistory == null || myPerspectives == null) {
                _uiState.update { reduce(it, PerspectiveMutation.BattleLoadFailed) }
                sendEvent(PerspectiveUiEvent.ShowLoadFailedToast)
                return@launch
            }

            val battle = PerspectiveBattleUiModel(
                battleTitle = myVoteHistory.battleTitle,
                opinionChanged = myVoteHistory.opinionChanged,
                voteOptions = voteStats.options.map { it.toUiModel() }
            )
            val mutation = PerspectiveMutation.BattleLoaded(
                battle = battle,
                classSetting = classSettingResult.getOrNull(),
                myPerspective = myPerspectives.firstOrNull()?.toUiModel()
            )
            _uiState.update { reduce(it, mutation) }
            if (classSettingResult.isFailure) sendEvent(PerspectiveUiEvent.ShowLoadFailedToast)
        }
    }

    private fun fetchMyPerspective(isEdited: Boolean) {
        viewModelScope.launch {
            getMyPerspectivesUseCase(target)
                .onSuccess { myPerspectives ->
                    val myPerspective = myPerspectives.firstOrNull()?.toUiModel()
                    val mutation = PerspectiveMutation.MyPerspectiveLoaded(myPerspective)
                    _uiState.update { reduce(it, mutation) }
                    if (myPerspective != null) syncPerspectives(myPerspective, isEdited)
                }
                .onFailure { sendEvent(PerspectiveUiEvent.ShowLoadFailedToast) }
        }
    }

    private suspend fun loadClassSetting(): Result<PerspectiveClassSettingUiModel?> =
        when (target) {
            is BattleTarget.General -> Result.success(null)

            is BattleTarget.Class -> getClassDetailUseCase(target.classId).map { it.toUiModel() }
        }

    private fun openClassResult(state: PerspectiveUiState) {
        val classId = route.classId ?: return

        val classSetting = state.classSetting
        val event = when {
            classSetting == null -> PerspectiveUiEvent.ShowLoadFailedToast
            classSetting.isCommentRequired && state.myPerspective == null -> PerspectiveUiEvent.ShowCommentRequiredToast
            else -> PerspectiveUiEvent.NavigateToClassResult(classId)
        }
        sendEvent(event)
    }

    private fun refresh(state: PerspectiveUiState) {
        if (!state.isRefreshEnabled) return

        refreshPerspectives()
        fetchBattle()
    }

    private fun toggleLike(state: PerspectiveUiState, action: PerspectiveUiAction.LikeClick) {
        if (action.isMine) {
            sendEvent(PerspectiveUiEvent.ShowOwnPerspectiveLikeToast)
            return
        }
        if (!state.isLikeEnabled) return

        viewModelScope.launch {
            togglePerspectiveLikeUseCase(action.perspectiveId, action.isLiked)
                .onSuccess { like ->
                    pagingLists.updateItems { item ->
                        if (item.perspectiveId == like.perspectiveId) {
                            item.copy(likeCount = like.likeCount, isLiked = like.isLiked)
                        } else {
                            item
                        }
                    }
                    _uiState.update { reduce(it, PerspectiveMutation.PerspectiveLikeToggled) }
                }
                .onFailure {
                    _uiState.update { reduce(it, PerspectiveMutation.RequestFailed) }
                    sendEvent(PerspectiveUiEvent.ShowActionFailedToast)
                }
        }
    }

    private fun submitPerspective(state: PerspectiveUiState, content: String) {
        if (!state.isSubmitEnabled(content)) return

        val editingPerspectiveId = state.editingPerspectiveId

        viewModelScope.launch {
            val result = if (editingPerspectiveId != null) {
                updatePerspectiveUseCase(editingPerspectiveId, content)
            } else {
                createPerspectiveUseCase(target, content)
            }
            result
                .onSuccess {
                    _uiState.update { reduce(it, PerspectiveMutation.PerspectiveSubmitted) }
                    inputFieldState.clearText()
                    sendEvent(PerspectiveUiEvent.HideKeyboard)
                    fetchMyPerspective(isEdited = editingPerspectiveId != null)
                }
                .onFailure { exception ->
                    val dialog = submitFailedDialog(exception, editingPerspectiveId)
                    if (dialog != null) {
                        val mutation = PerspectiveMutation.PerspectiveSubmitFailed(dialog)
                        _uiState.update { reduce(it, mutation) }
                    } else {
                        _uiState.update { reduce(it, PerspectiveMutation.RequestFailed) }
                        sendEvent(PerspectiveUiEvent.ShowActionFailedToast)
                    }
                }
        }
    }

    private fun submitFailedDialog(
        exception: Throwable,
        editingPerspectiveId: Long?
    ): PerspectiveDialog? {
        if (target is BattleTarget.General || editingPerspectiveId != null) return null

        return when ((exception as? ApiErrorException)?.code) {
            ClassErrorCode.CLASS_409_CLOSED,
            ClassErrorCode.CLASS_409_TICKET_ENDED -> PerspectiveDialog.ClassClosed

            else -> PerspectiveDialog.SubmitFailed
        }
    }

    private fun deletePerspective(state: PerspectiveUiState) {
        if (!state.isDeleteEnabled) return

        val perspectiveId = (state.dialog as? PerspectiveDialog.Delete)?.perspectiveId ?: return

        viewModelScope.launch {
            deletePerspectiveUseCase(perspectiveId)
                .onSuccess { removePerspective(perspectiveId) }
                .onFailure { exception ->
                    _uiState.update { reduce(it, PerspectiveMutation.RequestFailed) }
                    sendEvent(deleteFailedEvent(exception))
                }
        }
    }

    private fun deleteFailedEvent(exception: Throwable): PerspectiveUiEvent =
        when ((exception as? ApiErrorException)?.code) {
            ClassErrorCode.CLASS_409_PERSPECTIVE_REQUIRED -> PerspectiveUiEvent.ShowPerspectiveRequiredToast
            else -> PerspectiveUiEvent.ShowActionFailedToast
        }

    private fun reportPerspective(state: PerspectiveUiState) {
        if (!state.isReportEnabled) return

        val perspectiveId = (state.dialog as? PerspectiveDialog.Report)?.perspectiveId ?: return

        viewModelScope.launch {
            reportPerspectiveUseCase(perspectiveId)
                .onSuccess { result ->
                    _uiState.update { reduce(it, PerspectiveMutation.PerspectiveReported) }
                    sendEvent(result.toastEvent())
                }
                .onFailure {
                    _uiState.update { reduce(it, PerspectiveMutation.RequestFailed) }
                    sendEvent(PerspectiveUiEvent.ShowActionFailedToast)
                }
        }
    }

    private fun ReportPerspectiveResult.toastEvent(): PerspectiveUiEvent = when (this) {
        ReportPerspectiveResult.Reported -> PerspectiveUiEvent.ShowReportedToast

        ReportPerspectiveResult.AlreadyReported -> PerspectiveUiEvent.ShowAlreadyReportedToast
    }

    private fun updatePerspective(updated: PerspectiveUiModel) {
        pagingLists.updateItems { item ->
            if (item.perspectiveId == updated.perspectiveId) {
                item.copy(
                    content = updated.content,
                    likeCount = updated.likeCount,
                    commentCount = updated.commentCount,
                    isLiked = updated.isLiked
                )
            } else {
                item
            }
        }
    }

    private fun removePerspective(perspectiveId: Long) {
        pagingLists.removeItems { it.perspectiveId == perspectiveId }
        _uiState.update { reduce(it, PerspectiveMutation.PerspectiveDeleted(perspectiveId)) }
    }

    private fun syncPerspectives(myPerspective: PerspectiveUiModel, isEdited: Boolean) {
        val perspectiveId = myPerspective.perspectiveId
        val isPublished = myPerspective.status == PerspectiveStatus.PUBLISHED

        when {
            isPublished && isEdited -> {
                pagingLists.updateItems { item ->
                    if (item.perspectiveId == perspectiveId) {
                        item.copy(content = myPerspective.content)
                    } else {
                        item
                    }
                }
            }

            isPublished -> refreshPerspectives()

            isEdited -> pagingLists.removeItems { it.perspectiveId == perspectiveId }
        }
    }

    private fun refreshPerspectives() {
        val state = _uiState.value
        val optionAndSort = state.selectedOptionId to state.sort
        pagingLists.retainOnly(optionAndSort)
        pagingLists.refresh(optionAndSort)
    }
}