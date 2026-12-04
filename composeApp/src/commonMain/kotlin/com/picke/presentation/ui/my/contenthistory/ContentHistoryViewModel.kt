package com.picke.presentation.ui.my.contenthistory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import com.picke.domain.feature.mypage.usecase.GetContentHistoryUseCase
import com.picke.presentation.paging.CursorPagingCache
import com.picke.presentation.paging.toCursorPage
import com.picke.presentation.ui.my.contenthistory.model.ContentHistoryMutation
import com.picke.presentation.ui.my.contenthistory.model.ContentHistoryTab
import com.picke.presentation.ui.my.contenthistory.model.ContentHistoryUiAction
import com.picke.presentation.ui.my.contenthistory.model.ContentHistoryUiEvent
import com.picke.presentation.ui.my.contenthistory.model.ContentHistoryUiModel
import com.picke.presentation.ui.my.contenthistory.model.ContentHistoryUiState
import com.picke.presentation.ui.my.contenthistory.model.toUiModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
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

class ContentHistoryViewModel(
    private val getContentHistoryUseCase: GetContentHistoryUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ContentHistoryUiState())
    val uiState: StateFlow<ContentHistoryUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<ContentHistoryUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<ContentHistoryUiEvent> = _uiEvent.receiveAsFlow()

    private val pagingLists =
        CursorPagingCache(viewModelScope) { tab: ContentHistoryTab, cursor, size ->
            val result = getContentHistoryUseCase(
                cursor = cursor,
                size = size,
                activityType = tab.apiValue
            ).map { page -> page.toCursorPage { it.toUiModel() } }
            if (cursor == null) {
                _uiState.update { reduce(it, ContentHistoryMutation.HistoriesLoaded) }
            }
            result
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    val histories: Flow<PagingData<ContentHistoryUiModel>> = _uiState
        .map { it.selectedTab }
        .distinctUntilChanged()
        .flatMapLatest { tab -> pagingLists.get(tab) }

    fun onAction(action: ContentHistoryUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(state: ContentHistoryUiState, action: ContentHistoryUiAction) {
        when (action) {
            is ContentHistoryUiAction.StateOnly -> Unit

            ContentHistoryUiAction.BackClick -> sendEvent(ContentHistoryUiEvent.NavigateBack)

            ContentHistoryUiAction.Refresh -> refresh(state)

            is ContentHistoryUiAction.HistoryClick -> {
                sendEvent(ContentHistoryUiEvent.NavigateToComment(action.perspectiveId))
            }
        }
    }

    private fun sendEvent(event: ContentHistoryUiEvent) {
        _uiEvent.trySend(event)
    }

    private fun refresh(state: ContentHistoryUiState) {
        if (state.isRefreshing) return

        pagingLists.retainOnly(state.selectedTab)
        pagingLists.refresh(state.selectedTab)
    }
}