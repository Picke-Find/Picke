package com.picke.presentation.ui.explore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import com.picke.domain.feature.alarm.usecase.GetUnreadAlarmStatusUseCase
import com.picke.domain.feature.explore.usecase.SearchBattlesUseCase
import com.picke.presentation.paging.CursorPagingCache
import com.picke.presentation.paging.toCursorPage
import com.picke.presentation.ui.alarm.AlarmChangeBus
import com.picke.presentation.ui.alarm.model.AlarmChange
import com.picke.presentation.ui.explore.model.ExploreCategory
import com.picke.presentation.ui.explore.model.ExploreMutation
import com.picke.presentation.ui.explore.model.ExploreSort
import com.picke.presentation.ui.explore.model.ExploreUiAction
import com.picke.presentation.ui.explore.model.ExploreUiEvent
import com.picke.presentation.ui.explore.model.ExploreUiModel
import com.picke.presentation.ui.explore.model.ExploreUiState
import com.picke.presentation.ui.explore.model.toUiModel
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
import kotlinx.coroutines.launch

class ExploreViewModel(
    private val searchBattlesUseCase: SearchBattlesUseCase,
    private val getUnreadAlarmStatusUseCase: GetUnreadAlarmStatusUseCase,
    private val alarmChangeBus: AlarmChangeBus
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExploreUiState())
    val uiState: StateFlow<ExploreUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<ExploreUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<ExploreUiEvent> = _uiEvent.receiveAsFlow()

    private val pagingLists =
        CursorPagingCache(viewModelScope) { (category, sort): Pair<ExploreCategory, ExploreSort>, cursor, size ->
            val result = searchBattlesUseCase(
                category = category.apiValue,
                sort = sort.apiValue,
                cursor = cursor,
                size = size
            ).map { page -> page.toCursorPage { it.toUiModel() } }
            if (cursor == null) _uiState.update { reduce(it, ExploreMutation.BattlesLoaded) }
            result
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    val battles: Flow<PagingData<ExploreUiModel>> = _uiState
        .map { it.selectedCategory to it.sort }
        .distinctUntilChanged()
        .flatMapLatest { categoryAndSort -> pagingLists.get(categoryAndSort) }

    init {
        fetchAlarmStatus()
        observeAlarmChanges()
    }

    fun onAction(action: ExploreUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(state: ExploreUiState, action: ExploreUiAction) {
        when (action) {
            is ExploreUiAction.StateOnly -> Unit

            ExploreUiAction.AlarmClick -> sendEvent(ExploreUiEvent.NavigateToAlarm)

            ExploreUiAction.Refresh -> refresh(state)

            is ExploreUiAction.BattleClick -> sendEvent(ExploreUiEvent.NavigateToBattle(action.battleId))
        }
    }

    private fun sendEvent(event: ExploreUiEvent) {
        _uiEvent.trySend(event)
    }

    private fun observeAlarmChanges() {
        viewModelScope.launch {
            alarmChangeBus.changes.collect { change ->
                when (change) {
                    is AlarmChange.UnreadStatusUpdated -> {
                        val mutation = ExploreMutation.AlarmStatusLoaded(change.hasUnread)
                        _uiState.update { reduce(it, mutation) }
                    }
                }
            }
        }
    }

    private fun fetchAlarmStatus() {
        viewModelScope.launch {
            getUnreadAlarmStatusUseCase()
                .onSuccess { hasUnread ->
                    _uiState.update { reduce(it, ExploreMutation.AlarmStatusLoaded(hasUnread)) }
                }
        }
    }

    private fun refresh(state: ExploreUiState) {
        if (!state.isRefreshEnabled) return

        val categoryAndSort = state.selectedCategory to state.sort
        fetchAlarmStatus()
        pagingLists.retainOnly(categoryAndSort)
        pagingLists.refresh(categoryAndSort)
    }
}