package com.picke.presentation.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.picke.domain.feature.home.usecase.HomeUseCases
import com.picke.presentation.ui.home.model.HomeMutation
import com.picke.presentation.ui.home.model.HomeUiAction
import com.picke.presentation.ui.home.model.HomeUiEvent
import com.picke.presentation.ui.home.model.HomeUiState
import com.picke.presentation.ui.home.model.toUiModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val BEST_BATTLE_COUNT = 3

class HomeViewModel(
    private val homeUseCases: HomeUseCases
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<HomeUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<HomeUiEvent> = _uiEvent.receiveAsFlow()

    init {
        fetchHome()
    }

    fun onAction(action: HomeUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(state: HomeUiState, action: HomeUiAction) {
        when (action) {
            HomeUiAction.Refresh -> if (!state.isRefreshing) fetchHome()
        }
    }

    private fun sendEvent(event: HomeUiEvent) {
        _uiEvent.trySend(event)
    }

    private fun fetchHome() {
        viewModelScope.launch {
            val home = homeUseCases.fetchHomeDataUseCase().getOrNull()

            if (home == null) {
                _uiState.update { reduce(it, HomeMutation.HomeLoadFailed) }
                sendEvent(HomeUiEvent.ShowLoadFailedToast)
                return@launch
            }

            val mutation = HomeMutation.HomeLoaded(
                editorPicks = home.editorPicks.map { it.toUiModel() },
                trendingBattles = home.trendingBattles.map { it.toUiModel() },
                bestBattles = home.bestBattles.take(BEST_BATTLE_COUNT).map { it.toUiModel() },
                newBattles = home.newBattles.map { it.toUiModel() }
            )
            _uiState.update { reduce(it, mutation) }
        }
    }
}