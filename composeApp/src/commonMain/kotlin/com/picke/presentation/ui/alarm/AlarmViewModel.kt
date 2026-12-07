package com.picke.presentation.ui.alarm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import com.picke.domain.feature.alarm.usecase.GetAlarmsUseCase
import com.picke.presentation.paging.CursorPagingCache
import com.picke.presentation.paging.toCursorPage
import com.picke.presentation.ui.alarm.model.AlarmCategory
import com.picke.presentation.ui.alarm.model.AlarmUiAction
import com.picke.presentation.ui.alarm.model.AlarmUiEvent
import com.picke.presentation.ui.alarm.model.AlarmUiModel
import com.picke.presentation.ui.alarm.model.AlarmUiState
import com.picke.presentation.ui.alarm.model.toUiModel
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

class AlarmViewModel(
    private val getAlarmsUseCase: GetAlarmsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AlarmUiState())
    val uiState: StateFlow<AlarmUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<AlarmUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<AlarmUiEvent> = _uiEvent.receiveAsFlow()

    private val pagingLists =
        CursorPagingCache(viewModelScope) { category: AlarmCategory, cursor, size ->
            getAlarmsUseCase(
                category = category.apiValue,
                cursor = cursor,
                size = size
            ).map { page -> page.toCursorPage { it.toUiModel() } }
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    val alarms: Flow<PagingData<AlarmUiModel>> = _uiState
        .map { it.selectedCategory }
        .distinctUntilChanged()
        .flatMapLatest { category -> pagingLists.get(category) }

    fun onAction(action: AlarmUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(state: AlarmUiState, action: AlarmUiAction) {
        when (action) {
            is AlarmUiAction.StateOnly -> Unit

            AlarmUiAction.BackClick -> sendEvent(AlarmUiEvent.NavigateBack)
        }
    }

    private fun sendEvent(event: AlarmUiEvent) {
        _uiEvent.trySend(event)
    }
}