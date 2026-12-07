package com.picke.presentation.ui.todaybattle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.picke.domain.feature.todaybattle.usecase.FetchTodayBattlesUseCase
import com.picke.presentation.ui.todaybattle.model.TodayBattleMutation
import com.picke.presentation.ui.todaybattle.model.TodayBattleUiAction
import com.picke.presentation.ui.todaybattle.model.TodayBattleUiEvent
import com.picke.presentation.ui.todaybattle.model.TodayBattleUiState
import com.picke.presentation.ui.todaybattle.model.toUiModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TodayBattleViewModel(
    private val fetchTodayBattlesUseCase: FetchTodayBattlesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(TodayBattleUiState())
    val uiState: StateFlow<TodayBattleUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<TodayBattleUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<TodayBattleUiEvent> = _uiEvent.receiveAsFlow()

    init {
        fetchTodayBattles()
    }

    fun onAction(action: TodayBattleUiAction) {
        when (action) {
            TodayBattleUiAction.BackClick -> sendEvent(TodayBattleUiEvent.NavigateBack)
        }
    }

    private fun sendEvent(event: TodayBattleUiEvent) {
        _uiEvent.trySend(event)
    }

    private fun fetchTodayBattles() {
        viewModelScope.launch {
            fetchTodayBattlesUseCase()
                .onSuccess { todayBattle ->
                    val todayBattleUiModels = todayBattle.items.map { it.toUiModel() }
                    val mutation = TodayBattleMutation.TodayBattlesLoaded(todayBattleUiModels)
                    _uiState.update { reduce(it, mutation) }
                }
                .onFailure {
                    _uiState.update { reduce(it, TodayBattleMutation.TodayBattlesLoadFailed) }
                    sendEvent(TodayBattleUiEvent.ShowLoadFailedToast)
                }
        }
    }
}