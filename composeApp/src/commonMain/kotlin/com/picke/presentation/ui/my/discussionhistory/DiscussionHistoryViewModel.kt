package com.picke.presentation.ui.my.discussionhistory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import com.picke.domain.feature.mypage.usecase.GetDiscussionHistoryUseCase
import com.picke.presentation.paging.CursorPagingCache
import com.picke.presentation.paging.toCursorPage
import com.picke.presentation.ui.my.discussionhistory.model.DiscussionHistoryMutation
import com.picke.presentation.ui.my.discussionhistory.model.DiscussionHistoryUiAction
import com.picke.presentation.ui.my.discussionhistory.model.DiscussionHistoryUiEvent
import com.picke.presentation.ui.my.discussionhistory.model.DiscussionHistoryUiModel
import com.picke.presentation.ui.my.discussionhistory.model.DiscussionHistoryUiState
import com.picke.presentation.ui.my.discussionhistory.model.toUiModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update

class DiscussionHistoryViewModel(
    private val getDiscussionHistoryUseCase: GetDiscussionHistoryUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(DiscussionHistoryUiState())
    val uiState: StateFlow<DiscussionHistoryUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<DiscussionHistoryUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<DiscussionHistoryUiEvent> = _uiEvent.receiveAsFlow()

    private val pagingLists = CursorPagingCache(viewModelScope) { _: Unit, cursor, size ->
        val result = getDiscussionHistoryUseCase(cursor = cursor, size = size)
            .map { page -> page.toCursorPage { it.toUiModel() } }
        if (cursor == null) {
            _uiState.update { reduce(it, DiscussionHistoryMutation.HistoriesLoaded) }
        }
        result
    }

    val histories: Flow<PagingData<DiscussionHistoryUiModel>> = pagingLists.get(Unit)

    fun onAction(action: DiscussionHistoryUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(
        state: DiscussionHistoryUiState,
        action: DiscussionHistoryUiAction
    ) {
        when (action) {
            DiscussionHistoryUiAction.BackClick -> sendEvent(DiscussionHistoryUiEvent.NavigateBack)

            DiscussionHistoryUiAction.Refresh -> refresh(state)

            is DiscussionHistoryUiAction.HistoryClick -> {
                sendEvent(DiscussionHistoryUiEvent.NavigateToPerspective(action.battleId))
            }
        }
    }

    private fun sendEvent(event: DiscussionHistoryUiEvent) {
        _uiEvent.trySend(event)
    }

    private fun refresh(state: DiscussionHistoryUiState) {
        if (state.isRefreshing) return

        pagingLists.refresh(Unit)
    }
}