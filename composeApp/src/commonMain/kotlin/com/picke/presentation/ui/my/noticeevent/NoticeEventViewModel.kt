package com.picke.presentation.ui.my.noticeevent

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import androidx.paging.PagingData
import com.picke.domain.feature.alarm.usecase.GetAlarmsUseCase
import com.picke.presentation.navigation.AppRoute
import com.picke.presentation.paging.CursorPagingCache
import com.picke.presentation.paging.toCursorPage
import com.picke.presentation.ui.my.noticeevent.model.NoticeEventMutation
import com.picke.presentation.ui.my.noticeevent.model.NoticeEventTab
import com.picke.presentation.ui.my.noticeevent.model.NoticeEventUiAction
import com.picke.presentation.ui.my.noticeevent.model.NoticeEventUiEvent
import com.picke.presentation.ui.my.noticeevent.model.NoticeEventUiModel
import com.picke.presentation.ui.my.noticeevent.model.NoticeEventUiState
import com.picke.presentation.ui.my.noticeevent.model.toUiModel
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

class NoticeEventViewModel(
    savedStateHandle: SavedStateHandle,
    private val getAlarmsUseCase: GetAlarmsUseCase
) : ViewModel() {

    private val initialTab: NoticeEventTab =
        savedStateHandle.toRoute<AppRoute.NoticeEvent>().noticeEventTab
            ?.let(NoticeEventTab::from)
            ?: NoticeEventTab.NOTICE

    private val _uiState = MutableStateFlow(NoticeEventUiState(selectedTab = initialTab))
    val uiState: StateFlow<NoticeEventUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<NoticeEventUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<NoticeEventUiEvent> = _uiEvent.receiveAsFlow()

    private val pagingLists =
        CursorPagingCache(viewModelScope) { tab: NoticeEventTab, cursor, size ->
            val result = getAlarmsUseCase(
                category = tab.apiValue,
                cursor = cursor,
                size = size
            ).map { page -> page.toCursorPage { it.toUiModel() } }
            if (cursor == null) {
                _uiState.update { reduce(it, NoticeEventMutation.NoticeEventsLoaded) }
            }
            result
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    val noticeEvents: Flow<PagingData<NoticeEventUiModel>> = _uiState
        .map { it.selectedTab }
        .distinctUntilChanged()
        .flatMapLatest { tab -> pagingLists.get(tab) }

    fun onAction(action: NoticeEventUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(state: NoticeEventUiState, action: NoticeEventUiAction) {
        when (action) {
            is NoticeEventUiAction.StateOnly -> Unit

            NoticeEventUiAction.BackClick -> sendEvent(NoticeEventUiEvent.NavigateBack)

            NoticeEventUiAction.Refresh -> refresh(state)

            is NoticeEventUiAction.NoticeEventClick -> {
                val event = NoticeEventUiEvent.NavigateToNoticeEventDetail(
                    tab = action.item.type,
                    notificationId = action.item.notificationId
                )
                sendEvent(event)
            }
        }
    }

    private fun sendEvent(event: NoticeEventUiEvent) {
        _uiEvent.trySend(event)
    }

    private fun refresh(state: NoticeEventUiState) {
        if (state.isRefreshing) return

        pagingLists.retainOnly(state.selectedTab)
        pagingLists.refresh(state.selectedTab)
    }
}