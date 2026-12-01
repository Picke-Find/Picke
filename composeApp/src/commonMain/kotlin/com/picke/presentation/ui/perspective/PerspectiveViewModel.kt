package com.picke.presentation.ui.perspective

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.picke.domain.common.model.BattleTarget
import com.picke.domain.feature.perspective.usecase.CreatePerspectiveUseCase
import com.picke.domain.feature.perspective.usecase.DeletePerspectiveUseCase
import com.picke.domain.feature.perspective.usecase.GetMyPerspectivesUseCase
import com.picke.domain.feature.perspective.usecase.LoadPerspectivesUseCase
import com.picke.domain.feature.perspective.usecase.UpdatePerspectiveUseCase
import com.picke.domain.feature.vote.usecase.GetMyVoteHistoryUseCase
import com.picke.domain.feature.vote.usecase.GetVoteStatsUseCase
import com.picke.presentation.navigation.AppRoute
import com.picke.presentation.ui.perspective.model.PerspectiveBattleUiModel
import com.picke.presentation.ui.perspective.model.PerspectiveMutation
import com.picke.presentation.ui.perspective.model.PerspectiveSort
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
    private val createPerspectiveUseCase: CreatePerspectiveUseCase,
    private val updatePerspectiveUseCase: UpdatePerspectiveUseCase,
    private val deletePerspectiveUseCase: DeletePerspectiveUseCase,
    private val getVoteStatsUseCase: GetVoteStatsUseCase,
    private val getMyVoteHistoryUseCase: GetMyVoteHistoryUseCase
) : ViewModel() {

    private val battleId: Long = checkNotNull(savedStateHandle.get<Long>(AppRoute.ARG_BATTLE_ID))
    private val target: BattleTarget = BattleTarget.General(battleId)

    private val _uiState = MutableStateFlow(PerspectiveUiState())
    val uiState: StateFlow<PerspectiveUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<PerspectiveUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<PerspectiveUiEvent> = _uiEvent.receiveAsFlow()

    val inputFieldState = TextFieldState()

    init {
        fetchPerspectives(_uiState.value)
    }

    fun onAction(action: PerspectiveUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(state: PerspectiveUiState, action: PerspectiveUiAction) {
        when (action) {
            is PerspectiveUiAction.StateOnly -> Unit

            PerspectiveUiAction.BackClick -> sendEvent(PerspectiveUiEvent.NavigateBack)

            is PerspectiveUiAction.OptionTabSelect -> selectOption(state, action.optionId)

            is PerspectiveUiAction.SortSelect -> selectSort(state, action.sort)

            PerspectiveUiAction.Refresh -> refreshPerspectives(state)

            PerspectiveUiAction.ListEndReach -> fetchNextPerspectives(state)

            is PerspectiveUiAction.EditClick -> inputFieldState.setTextAndPlaceCursorAtEnd(action.content)

            is PerspectiveUiAction.SubmitClick -> submitPerspective(state, action.content)

            PerspectiveUiAction.DeleteConfirm -> deletePerspective(state)
        }
    }

    private fun sendEvent(event: PerspectiveUiEvent) {
        _uiEvent.trySend(event)
    }

    private fun fetchPerspectives(state: PerspectiveUiState) {
        val optionId = state.selectedOptionId
        val sort = state.sort

        viewModelScope.launch {
            val voteStatsDeferred = async { getVoteStatsUseCase(target) }
            val myVoteHistoryDeferred = async { getMyVoteHistoryUseCase(target) }
            val myPerspectivesDeferred = async { getMyPerspectivesUseCase(target) }
            val pageDeferred = async {
                loadPerspectivesUseCase(
                    target = target,
                    cursor = null,
                    optionId = optionId,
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

            val battle = PerspectiveBattleUiModel(
                battleTitle = myVoteHistory.battleTitle,
                opinionChanged = myVoteHistory.opinionChanged,
                voteOptions = voteStats.options.map { it.toUiModel() }
            )
            val mutation = PerspectiveMutation.PerspectivesLoaded(
                battle = battle,
                myPerspective = myPerspectives.firstOrNull()?.toUiModel(),
                optionId = optionId,
                sort = sort,
                page = page.toUiModel()
            )
            _uiState.update { reduce(it, mutation) }
        }
    }

    private fun fetchPerspectivePage(
        optionId: Long?,
        sort: PerspectiveSort,
        cursor: String?
    ) {
        viewModelScope.launch {
            loadPerspectivesUseCase(
                target = target,
                cursor = cursor,
                optionId = optionId,
                sort = sort.apiValue
            ).onSuccess { page ->
                val mutation = PerspectiveMutation.PerspectivePageLoaded(
                    optionId = optionId,
                    sort = sort,
                    page = page.toUiModel()
                )
                _uiState.update { reduce(it, mutation) }
            }.onFailure {
                val mutation = PerspectiveMutation.PerspectivePageLoadFailed(optionId, sort)
                _uiState.update { reduce(it, mutation) }
                sendEvent(PerspectiveUiEvent.ShowLoadFailedToast)
            }
        }
    }

    private fun selectOption(state: PerspectiveUiState, optionId: Long?) {
        if (state.lists.containsKey(optionId)) return
        if (!state.listOrSeed(optionId).isFirstFetchNeeded) return

        fetchPerspectivePage(optionId = optionId, sort = state.sort, cursor = null)
    }

    private fun selectSort(state: PerspectiveUiState, sort: PerspectiveSort) {
        if (state.sort == sort) return

        fetchPerspectivePage(optionId = state.selectedOptionId, sort = sort, cursor = null)
    }

    private fun refreshPerspectives(state: PerspectiveUiState) {
        if (!state.isRefreshEnabled) return

        fetchPerspectives(state)
    }

    private fun fetchNextPerspectives(state: PerspectiveUiState) {
        val list = state.selectedList
        if (!list.isNextFetchEnabled) return

        fetchPerspectivePage(
            optionId = state.selectedOptionId,
            sort = state.sort,
            cursor = list.nextCursor
        )
    }

    private fun submitPerspective(state: PerspectiveUiState, content: String) {
        if (!state.isSubmitEnabled(content)) return

        val editingPerspectiveId = state.editingPerspectiveId

        viewModelScope.launch {
            val result = if (editingPerspectiveId != null) {
                updatePerspectiveUseCase(editingPerspectiveId, content)
            } else {
                createPerspectiveUseCase(target, content)
            }
            result
                .onSuccess {
                    _uiState.update { reduce(it, PerspectiveMutation.PerspectiveSubmitted) }
                    inputFieldState.clearText()
                    sendEvent(PerspectiveUiEvent.HideKeyboard)
                    fetchPerspectives(_uiState.value)
                }
                .onFailure {
                    _uiState.update { reduce(it, PerspectiveMutation.RequestFailed) }
                    sendEvent(PerspectiveUiEvent.ShowActionFailedToast)
                }
        }
    }

    private fun deletePerspective(state: PerspectiveUiState) {
        if (!state.isDeleteEnabled) return

        val perspectiveId = state.deletingPerspectiveId ?: return

        viewModelScope.launch {
            deletePerspectiveUseCase(perspectiveId)
                .onSuccess {
                    val mutation = PerspectiveMutation.PerspectiveDeleted(perspectiveId)
                    _uiState.update { reduce(it, mutation) }
                }
                .onFailure {
                    _uiState.update { reduce(it, PerspectiveMutation.RequestFailed) }
                    sendEvent(PerspectiveUiEvent.ShowActionFailedToast)
                }
        }
    }
}