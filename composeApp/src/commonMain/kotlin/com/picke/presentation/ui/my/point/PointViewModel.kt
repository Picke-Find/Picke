package com.picke.presentation.ui.my.point

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import com.picke.domain.feature.mypage.usecase.GetPointHistoryUseCase
import com.picke.presentation.paging.CursorPagingCache
import com.picke.presentation.paging.toCursorPage
import com.picke.presentation.ui.my.point.model.PointHistoryUiModel
import com.picke.presentation.ui.my.point.model.PointMutation
import com.picke.presentation.ui.my.point.model.PointUiAction
import com.picke.presentation.ui.my.point.model.PointUiEvent
import com.picke.presentation.ui.my.point.model.PointUiState
import com.picke.presentation.ui.my.point.model.toUiModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update

class PointViewModel(
    private val getPointHistoryUseCase: GetPointHistoryUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(PointUiState())
    val uiState: StateFlow<PointUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<PointUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<PointUiEvent> = _uiEvent.receiveAsFlow()

    private val pagingLists = CursorPagingCache(viewModelScope) { _: Unit, cursor, size ->
        val result = getPointHistoryUseCase(cursor = cursor, size = size)
            .map { page -> page.toCursorPage { it.toUiModel() } }
        if (cursor == null) _uiState.update { reduce(it, PointMutation.HistoriesLoaded) }
        result
    }

    val histories: Flow<PagingData<PointHistoryUiModel>> = pagingLists.get(Unit)

    fun onAction(action: PointUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(state: PointUiState, action: PointUiAction) {
        when (action) {
            is PointUiAction.StateOnly -> Unit

            PointUiAction.BackClick -> sendEvent(PointUiEvent.NavigateBack)

            PointUiAction.Refresh -> refresh(state)

            PointUiAction.ProposalConfirm -> sendEvent(PointUiEvent.NavigateToBattleProposal)
        }
    }

    private fun sendEvent(event: PointUiEvent) {
        _uiEvent.trySend(event)
    }

    private fun refresh(state: PointUiState) {
        if (state.isRefreshing) return

        pagingLists.refresh(Unit)
    }
}