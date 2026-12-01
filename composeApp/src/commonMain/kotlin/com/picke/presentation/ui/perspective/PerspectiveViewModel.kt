package com.picke.presentation.ui.perspective

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.picke.domain.common.model.BattleTarget
import com.picke.domain.feature.perspective.usecase.GetMyPerspectivesUseCase
import com.picke.domain.feature.perspective.usecase.LoadPerspectivesUseCase
import com.picke.domain.feature.vote.usecase.GetMyVoteHistoryUseCase
import com.picke.domain.feature.vote.usecase.GetVoteStatsUseCase
import com.picke.presentation.navigation.AppRoute
import com.picke.presentation.ui.perspective.model.PerspectiveMutation
import com.picke.presentation.ui.perspective.model.PerspectiveUiAction
import com.picke.presentation.ui.perspective.model.PerspectiveUiEvent
import com.picke.presentation.ui.perspective.model.PerspectiveUiState
import com.picke.presentation.ui.perspective.model.toUiModel
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PerspectiveViewModel(
    savedStateHandle: SavedStateHandle,
    private val loadPerspectivesUseCase: LoadPerspectivesUseCase,
    private val getMyPerspectivesUseCase: GetMyPerspectivesUseCase,
    private val getVoteStatsUseCase: GetVoteStatsUseCase,
    private val getMyVoteHistoryUseCase: GetMyVoteHistoryUseCase
) : ViewModel() {

    private val battleId: Long = checkNotNull(savedStateHandle.get<Long>(AppRoute.ARG_BATTLE_ID))
    private val target: BattleTarget = BattleTarget.General(battleId)

    private val _uiState = MutableStateFlow(PerspectiveUiState())
    val uiState: StateFlow<PerspectiveUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<PerspectiveUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<PerspectiveUiEvent> = _uiEvent.receiveAsFlow()

    init {
        fetchPerspectives()
    }

    fun onAction(action: PerspectiveUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(state: PerspectiveUiState, action: PerspectiveUiAction) {
        when (action) {
            PerspectiveUiAction.BackClick -> sendEvent(PerspectiveUiEvent.NavigateBack)

            PerspectiveUiAction.Refresh -> refreshPerspectives(state)

            PerspectiveUiAction.ListEndReach -> fetchNextPerspectives(state)
        }
    }

    private fun sendEvent(event: PerspectiveUiEvent) {
        _uiEvent.trySend(event)
    }

    private fun fetchPerspectives() {
        val sort = _uiState.value.sort

        viewModelScope.launch {
            val voteStatsDeferred = async { getVoteStatsUseCase(target) }
            val myVoteHistoryDeferred = async { getMyVoteHistoryUseCase(target) }
            val myPerspectivesDeferred = async { getMyPerspectivesUseCase(target) }
            val pageDeferred = async {
                loadPerspectivesUseCase(
                    target = target,
                    cursor = null,
                    optionId = null,
                    sort = sort.apiValue
                )
            }
            val voteStats = voteStatsDeferred.await().getOrNull()
            val myVoteHistory = myVoteHistoryDeferred.await().getOrNull()
            val myPerspectives = myPerspectivesDeferred.await().getOrNull()
            val page = pageDeferred.await().getOrNull()

            if (voteStats == null || myVoteHistory == null || myPerspectives == null || page == null) {
                _uiState.update { reduce(it, PerspectiveMutation.PerspectivesLoadFailed) }
                sendEvent(PerspectiveUiEvent.ShowLoadFailedToast)
                return@launch
            }

            val mutation = PerspectiveMutation.PerspectivesLoaded(
                battleTitle = myVoteHistory.battleTitle,
                opinionChanged = myVoteHistory.opinionChanged,
                voteOptions = voteStats.options.map { it.toUiModel() },
                myPerspective = myPerspectives.firstOrNull()?.toUiModel(),
                page = page.toUiModel()
            )
            _uiState.update { reduce(it, mutation) }
        }
    }

    private fun fetchNextPerspectives(state: PerspectiveUiState) {
        if (!state.isNextFetchEnabled) return

        viewModelScope.launch {
            loadPerspectivesUseCase(
                target = target,
                cursor = state.nextCursor,
                optionId = null,
                sort = state.sort.apiValue
            ).onSuccess { page ->
                _uiState.update {
                    reduce(it, PerspectiveMutation.NextPerspectivesLoaded(page.toUiModel()))
                }
            }.onFailure {
                _uiState.update { reduce(it, PerspectiveMutation.NextPerspectivesLoadFailed) }
                sendEvent(PerspectiveUiEvent.ShowLoadFailedToast)
            }
        }
    }

    private fun refreshPerspectives(state: PerspectiveUiState) {
        if (!state.isRefreshEnabled) return

        fetchPerspectives()
    }
}