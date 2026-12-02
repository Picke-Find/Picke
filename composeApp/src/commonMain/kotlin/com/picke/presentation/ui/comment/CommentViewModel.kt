package com.picke.presentation.ui.comment

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import com.picke.domain.feature.comment.usecase.LoadCommentsUseCase
import com.picke.domain.feature.perspective.usecase.LoadMainPerspectiveUseCase
import com.picke.presentation.navigation.AppRoute
import com.picke.presentation.paging.CursorPagingCache
import com.picke.presentation.paging.toCursorPage
import com.picke.presentation.ui.comment.model.CommentMutation
import com.picke.presentation.ui.comment.model.CommentUiAction
import com.picke.presentation.ui.comment.model.CommentUiEvent
import com.picke.presentation.ui.comment.model.CommentUiModel
import com.picke.presentation.ui.comment.model.CommentUiState
import com.picke.presentation.ui.comment.model.toUiModel
import com.picke.presentation.ui.perspective.model.toUiModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CommentViewModel(
    savedStateHandle: SavedStateHandle,
    private val loadMainPerspectiveUseCase: LoadMainPerspectiveUseCase,
    private val loadCommentsUseCase: LoadCommentsUseCase
) : ViewModel() {

    private val perspectiveId: Long =
        checkNotNull(savedStateHandle.get<Long>(AppRoute.ARG_PERSPECTIVE_ID))

    private val _uiState = MutableStateFlow(CommentUiState())
    val uiState: StateFlow<CommentUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<CommentUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<CommentUiEvent> = _uiEvent.receiveAsFlow()

    private val pagingLists = CursorPagingCache(viewModelScope) { _: Unit, cursor, size ->
        loadCommentsUseCase(
            perspectiveId = perspectiveId,
            cursor = cursor,
            size = size
        ).map { page -> page.toCursorPage { it.toUiModel() } }
    }

    val comments: Flow<PagingData<CommentUiModel>> = pagingLists.get(Unit)

    init {
        fetchPerspective()
    }

    fun onAction(action: CommentUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(state: CommentUiState, action: CommentUiAction) {
        when (action) {
            CommentUiAction.BackClick -> sendEvent(CommentUiEvent.NavigateBack)

            CommentUiAction.Refresh -> refresh(state)
        }
    }

    private fun sendEvent(event: CommentUiEvent) {
        _uiEvent.trySend(event)
    }

    private fun fetchPerspective() {
        viewModelScope.launch {
            loadMainPerspectiveUseCase(perspectiveId)
                .onSuccess { perspective ->
                    val mutation = CommentMutation.PerspectiveLoaded(perspective.toUiModel())
                    _uiState.update { reduce(it, mutation) }
                }
                .onFailure {
                    _uiState.update { reduce(it, CommentMutation.PerspectiveLoadFailed) }
                    sendEvent(CommentUiEvent.ShowLoadFailedToast)
                }
        }
    }

    private fun refresh(state: CommentUiState) {
        if (!state.isRefreshEnabled) return

        pagingLists.refresh(Unit)
        fetchPerspective()
    }
}