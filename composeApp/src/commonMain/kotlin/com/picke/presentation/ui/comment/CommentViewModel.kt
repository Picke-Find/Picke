package com.picke.presentation.ui.comment

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import androidx.paging.PagingData
import com.picke.domain.common.exception.ApiErrorException
import com.picke.domain.feature.classroom.usecase.GetClassDetailUseCase
import com.picke.domain.feature.comment.usecase.CreateCommentUseCase
import com.picke.domain.feature.comment.usecase.DeleteCommentUseCase
import com.picke.domain.feature.comment.usecase.LoadCommentsUseCase
import com.picke.domain.feature.comment.usecase.ReportCommentResult
import com.picke.domain.feature.comment.usecase.ReportCommentUseCase
import com.picke.domain.feature.comment.usecase.ToggleCommentLikeUseCase
import com.picke.domain.feature.comment.usecase.UpdateCommentUseCase
import com.picke.domain.feature.perspective.usecase.DeletePerspectiveUseCase
import com.picke.domain.feature.perspective.usecase.LoadMainPerspectiveUseCase
import com.picke.domain.feature.perspective.usecase.ReportPerspectiveResult
import com.picke.domain.feature.perspective.usecase.ReportPerspectiveUseCase
import com.picke.domain.feature.perspective.usecase.TogglePerspectiveLikeUseCase
import com.picke.domain.feature.perspective.usecase.UpdatePerspectiveUseCase
import com.picke.presentation.navigation.AppRoute
import com.picke.presentation.paging.CursorPage
import com.picke.presentation.paging.CursorPagingCache
import com.picke.presentation.paging.toCursorPage
import com.picke.presentation.ui.classroom.model.ClassErrorCode
import com.picke.presentation.ui.comment.model.CommentDialog
import com.picke.presentation.ui.comment.model.CommentEditTarget
import com.picke.presentation.ui.comment.model.CommentMutation
import com.picke.presentation.ui.comment.model.CommentUiAction
import com.picke.presentation.ui.comment.model.CommentUiEvent
import com.picke.presentation.ui.comment.model.CommentUiModel
import com.picke.presentation.ui.comment.model.CommentUiState
import com.picke.presentation.ui.comment.model.toUiModel
import com.picke.presentation.ui.perspective.PerspectiveChangeBus
import com.picke.presentation.ui.perspective.model.PerspectiveChange
import com.picke.presentation.ui.perspective.model.toUiModel
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CommentViewModel(
    savedStateHandle: SavedStateHandle,
    private val loadMainPerspectiveUseCase: LoadMainPerspectiveUseCase,
    private val togglePerspectiveLikeUseCase: TogglePerspectiveLikeUseCase,
    private val updatePerspectiveUseCase: UpdatePerspectiveUseCase,
    private val deletePerspectiveUseCase: DeletePerspectiveUseCase,
    private val reportPerspectiveUseCase: ReportPerspectiveUseCase,
    private val loadCommentsUseCase: LoadCommentsUseCase,
    private val createCommentUseCase: CreateCommentUseCase,
    private val updateCommentUseCase: UpdateCommentUseCase,
    private val deleteCommentUseCase: DeleteCommentUseCase,
    private val toggleCommentLikeUseCase: ToggleCommentLikeUseCase,
    private val reportCommentUseCase: ReportCommentUseCase,
    private val getClassDetailUseCase: GetClassDetailUseCase,
    private val perspectiveChangeBus: PerspectiveChangeBus
) : ViewModel() {

    private val route: AppRoute.Comment = savedStateHandle.toRoute()

    private val perspectiveId: Long = route.perspectiveId
    private val scrollTargetCommentId: Long? = route.commentId
    private val classId: Long? = route.classId

    private val _uiState =
        MutableStateFlow(CommentUiState(scrollTargetCommentId = scrollTargetCommentId))
    val uiState: StateFlow<CommentUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<CommentUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<CommentUiEvent> = _uiEvent.receiveAsFlow()

    val inputFieldState = TextFieldState()

    private val pagingLists = CursorPagingCache(viewModelScope) { _: Unit, cursor, size ->
        val result = loadCommentsUseCase(
            perspectiveId = perspectiveId,
            cursor = cursor,
            size = size
        ).map { page -> page.toCursorPage { it.toUiModel() } }
        searchScrollTarget(result.getOrNull())
        result
    }

    val comments: Flow<PagingData<CommentUiModel>> = pagingLists.get(Unit)

    init {
        observePerspective()
        fetchPerspective()
    }

    fun onAction(action: CommentUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(state: CommentUiState, action: CommentUiAction) {
        when (action) {
            is CommentUiAction.StateOnly -> Unit

            CommentUiAction.BackClick -> sendEvent(CommentUiEvent.NavigateBack)

            CommentUiAction.Refresh -> refresh(state)

            is CommentUiAction.PerspectiveLikeClick -> togglePerspectiveLike(state, action)

            is CommentUiAction.PerspectiveEditClick -> fillInput(action.content)

            is CommentUiAction.CommentLikeClick -> toggleCommentLike(state, action)

            is CommentUiAction.CommentEditClick -> fillInput(action.content)

            is CommentUiAction.SubmitClick -> submitInput(state, action.content)

            CommentUiAction.DeleteConfirm -> delete(state)

            CommentUiAction.ReportConfirm -> report(state)
        }
    }

    private fun sendEvent(event: CommentUiEvent) {
        _uiEvent.trySend(event)
    }

    private fun observePerspective() {
        viewModelScope.launch {
            _uiState
                .mapNotNull { it.perspective }
                .distinctUntilChanged()
                .collect { perspective ->
                    perspectiveChangeBus.send(PerspectiveChange.Updated(perspective))
                }
        }
    }

    private fun fetchPerspective() {
        viewModelScope.launch {
            val perspectiveDeferred = async { loadMainPerspectiveUseCase(perspectiveId) }
            val isClassClosedDeferred = async { loadIsClassClosed() }
            val perspective = perspectiveDeferred.await().getOrElse {
                _uiState.update { reduce(it, CommentMutation.PerspectiveLoadFailed) }
                sendEvent(CommentUiEvent.ShowLoadFailedToast)
                return@launch
            }
            val isClassClosedResult = isClassClosedDeferred.await()

            val mutation = CommentMutation.PerspectiveLoaded(
                perspective = perspective.toUiModel(),
                isClassClosed = isClassClosedResult.getOrDefault(false)
            )
            _uiState.update { reduce(it, mutation) }
            if (isClassClosedResult.isFailure) sendEvent(CommentUiEvent.ShowLoadFailedToast)
        }
    }

    private suspend fun loadIsClassClosed(): Result<Boolean> =
        when (classId) {
            null -> Result.success(false)
            else -> getClassDetailUseCase(classId).map { it.closed }
        }

    private fun searchScrollTarget(page: CursorPage<CommentUiModel>?) {
        val targetCommentId = _uiState.value.scrollTargetCommentId ?: return
        val mutation = CommentMutation.ScrollTargetSearched(
            isFound = page?.items.orEmpty().any { it.commentId == targetCommentId },
            isLastPage = page?.nextCursor == null
        )
        _uiState.update { reduce(it, mutation) }
    }

    private fun refresh(state: CommentUiState) {
        if (!state.isRefreshEnabled) return

        pagingLists.refresh(Unit)
        fetchPerspective()
    }

    private fun togglePerspectiveLike(
        state: CommentUiState,
        action: CommentUiAction.PerspectiveLikeClick
    ) {
        if (action.isMine) {
            sendEvent(CommentUiEvent.ShowOwnPerspectiveLikeToast)
            return
        }
        if (!state.isLikeEnabled) return

        viewModelScope.launch {
            togglePerspectiveLikeUseCase(perspectiveId, action.isLiked)
                .onSuccess { like ->
                    val mutation = CommentMutation.PerspectiveLikeToggled(
                        likeCount = like.likeCount,
                        isLiked = like.isLiked
                    )
                    _uiState.update { reduce(it, mutation) }
                }
                .onFailure {
                    _uiState.update { reduce(it, CommentMutation.RequestFailed) }
                    sendEvent(CommentUiEvent.ShowActionFailedToast)
                }
        }
    }

    private fun fillInput(content: String) {
        inputFieldState.setTextAndPlaceCursorAtEnd(content)
    }

    private fun toggleCommentLike(state: CommentUiState, action: CommentUiAction.CommentLikeClick) {
        if (action.isMine) {
            sendEvent(CommentUiEvent.ShowOwnCommentLikeToast)
            return
        }
        if (!state.isLikeEnabled) return

        viewModelScope.launch {
            toggleCommentLikeUseCase(action.commentId, action.isLiked)
                .onSuccess { like ->
                    pagingLists.updateItems { item ->
                        if (item.commentId == action.commentId) {
                            item.copy(likeCount = like.likeCount, isLiked = like.isLiked)
                        } else {
                            item
                        }
                    }
                    _uiState.update { reduce(it, CommentMutation.CommentLikeToggled) }
                }
                .onFailure {
                    _uiState.update { reduce(it, CommentMutation.RequestFailed) }
                    sendEvent(CommentUiEvent.ShowActionFailedToast)
                }
        }
    }

    private fun submitInput(state: CommentUiState, content: String) {
        if (!state.isSubmitEnabled(content)) return

        when (val editTarget = state.editTarget) {
            CommentEditTarget.Perspective -> updatePerspective(content)

            is CommentEditTarget.Comment -> updateComment(editTarget.commentId, content)

            null -> createComment(content)
        }
    }

    private fun updatePerspective(content: String) {
        viewModelScope.launch {
            updatePerspectiveUseCase(perspectiveId, content)
                .onSuccess { finishInput(CommentMutation.PerspectiveUpdated(content)) }
                .onFailure {
                    _uiState.update { reduce(it, CommentMutation.RequestFailed) }
                    sendEvent(CommentUiEvent.ShowActionFailedToast)
                }
        }
    }

    private fun updateComment(commentId: Long, content: String) {
        viewModelScope.launch {
            updateCommentUseCase(perspectiveId, commentId, content)
                .onSuccess {
                    pagingLists.updateItems { item ->
                        if (item.commentId == commentId) item.copy(content = content) else item
                    }
                    finishInput(CommentMutation.CommentUpdated)
                }
                .onFailure {
                    _uiState.update { reduce(it, CommentMutation.RequestFailed) }
                    sendEvent(CommentUiEvent.ShowActionFailedToast)
                }
        }
    }

    private fun createComment(content: String) {
        viewModelScope.launch {
            createCommentUseCase(perspectiveId, content)
                .onSuccess {
                    pagingLists.refresh(Unit)
                    finishInput(CommentMutation.CommentCreated)
                }
                .onFailure {
                    _uiState.update { reduce(it, CommentMutation.RequestFailed) }
                    sendEvent(CommentUiEvent.ShowActionFailedToast)
                }
        }
    }

    private fun finishInput(mutation: CommentMutation) {
        _uiState.update { reduce(it, mutation) }
        inputFieldState.clearText()
        sendEvent(CommentUiEvent.HideKeyboard)
    }

    private fun delete(state: CommentUiState) {
        if (!state.isDeleteEnabled) return

        when (val dialog = state.dialog) {
            CommentDialog.PerspectiveDelete -> deletePerspective()

            is CommentDialog.CommentDelete -> deleteComment(dialog.commentId)

            CommentDialog.PerspectiveReport, is CommentDialog.CommentReport, null -> Unit
        }
    }

    private fun deletePerspective() {
        viewModelScope.launch {
            deletePerspectiveUseCase(perspectiveId)
                .onSuccess {
                    perspectiveChangeBus.send(PerspectiveChange.Deleted(perspectiveId))
                    sendEvent(CommentUiEvent.NavigateBack)
                }
                .onFailure { exception ->
                    _uiState.update { reduce(it, CommentMutation.RequestFailed) }
                    sendEvent(perspectiveDeleteFailedEvent(exception))
                }
        }
    }

    private fun perspectiveDeleteFailedEvent(exception: Throwable): CommentUiEvent =
        when ((exception as? ApiErrorException)?.code) {
            ClassErrorCode.CLASS_409_PERSPECTIVE_REQUIRED -> CommentUiEvent.ShowPerspectiveRequiredToast
            else -> CommentUiEvent.ShowActionFailedToast
        }

    private fun deleteComment(commentId: Long) {
        viewModelScope.launch {
            deleteCommentUseCase(perspectiveId, commentId)
                .onSuccess {
                    pagingLists.removeItems { it.commentId == commentId }
                    _uiState.update { reduce(it, CommentMutation.CommentDeleted(commentId)) }
                }
                .onFailure {
                    _uiState.update { reduce(it, CommentMutation.RequestFailed) }
                    sendEvent(CommentUiEvent.ShowActionFailedToast)
                }
        }
    }

    private fun report(state: CommentUiState) {
        if (!state.isReportEnabled) return

        when (val dialog = state.dialog) {
            CommentDialog.PerspectiveReport -> reportPerspective()

            is CommentDialog.CommentReport -> reportComment(dialog.commentId)

            CommentDialog.PerspectiveDelete, is CommentDialog.CommentDelete, null -> Unit
        }
    }

    private fun reportPerspective() {
        viewModelScope.launch {
            reportPerspectiveUseCase(perspectiveId)
                .onSuccess { result ->
                    _uiState.update { reduce(it, CommentMutation.PerspectiveReported) }
                    sendEvent(result.toastEvent())
                }
                .onFailure {
                    _uiState.update { reduce(it, CommentMutation.RequestFailed) }
                    sendEvent(CommentUiEvent.ShowActionFailedToast)
                }
        }
    }

    private fun reportComment(commentId: Long) {
        viewModelScope.launch {
            reportCommentUseCase(perspectiveId, commentId)
                .onSuccess { result ->
                    _uiState.update { reduce(it, CommentMutation.CommentReported) }
                    sendEvent(result.toastEvent())
                }
                .onFailure {
                    _uiState.update { reduce(it, CommentMutation.RequestFailed) }
                    sendEvent(CommentUiEvent.ShowActionFailedToast)
                }
        }
    }

    private fun ReportPerspectiveResult.toastEvent(): CommentUiEvent = when (this) {
        ReportPerspectiveResult.Reported -> CommentUiEvent.ShowReportedToast

        ReportPerspectiveResult.AlreadyReported -> CommentUiEvent.ShowAlreadyReportedToast
    }

    private fun ReportCommentResult.toastEvent(): CommentUiEvent = when (this) {
        ReportCommentResult.Reported -> CommentUiEvent.ShowReportedToast

        ReportCommentResult.AlreadyReported -> CommentUiEvent.ShowAlreadyReportedToast
    }
}