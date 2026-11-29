package com.picke.presentation.ui.vote

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.picke.domain.feature.battle.usecase.GetBattleDetailUseCase
import com.picke.domain.feature.vote.usecase.SubmitVoteResult
import com.picke.domain.feature.vote.usecase.SubmitVoteUseCase
import com.picke.presentation.navigation.AppRoute
import com.picke.presentation.ui.vote.model.VoteMutation
import com.picke.presentation.ui.vote.model.VoteType
import com.picke.presentation.ui.vote.model.VoteUiAction
import com.picke.presentation.ui.vote.model.VoteUiEvent
import com.picke.presentation.ui.vote.model.VoteUiState
import com.picke.presentation.ui.vote.model.toUiModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class VoteViewModel(
    voteType: VoteType,
    savedStateHandle: SavedStateHandle,
    private val getBattleDetailUseCase: GetBattleDetailUseCase,
    private val submitVoteUseCase: SubmitVoteUseCase
) : ViewModel() {

    private val battleId: Long = checkNotNull(savedStateHandle.get<Long>(AppRoute.ARG_BATTLE_ID))

    private val _uiState = MutableStateFlow(VoteUiState(voteType = voteType))
    val uiState: StateFlow<VoteUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<VoteUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<VoteUiEvent> = _uiEvent.receiveAsFlow()

    init {
        fetchBattleDetail()
    }

    fun onAction(action: VoteUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(state: VoteUiState, action: VoteUiAction) {
        when (action) {
            is VoteUiAction.StateOnly -> Unit

            VoteUiAction.BackClick -> sendEvent(VoteUiEvent.NavigateBack)

            VoteUiAction.SubmitClick -> if (state.isSubmitEnabled) submitVote(state)
        }
    }

    private fun sendEvent(event: VoteUiEvent) {
        _uiEvent.trySend(event)
    }

    private fun fetchBattleDetail() {
        viewModelScope.launch {
            getBattleDetailUseCase(battleId)
                .onSuccess { battleDetail ->
                    _uiState.update {
                        reduce(it, VoteMutation.BattleDetailLoaded(battleDetail.toUiModel()))
                    }
                }
                .onFailure {
                    _uiState.update { reduce(it, VoteMutation.BattleDetailLoadFailed) }
                    sendEvent(VoteUiEvent.ShowLoadFailedToast)
                }
        }
    }

    private fun submitVote(state: VoteUiState) {
        val optionId = state.selectedOptionId ?: return

        viewModelScope.launch {
            submitVoteUseCase(
                battleId = battleId,
                optionId = optionId,
                isPreVote = state.voteType == VoteType.PRE
            ).onSuccess { result ->
                when (result) {
                    SubmitVoteResult.Success -> {
                        sendEvent(voteSubmittedEvent(state.voteType))
                    }

                    SubmitVoteResult.InsufficientPoints -> {
                        _uiState.update { reduce(it, VoteMutation.PointShortage) }
                    }
                }
            }.onFailure {
                _uiState.update { reduce(it, VoteMutation.RequestFailed) }
                sendEvent(VoteUiEvent.ShowActionFailedToast)
            }
        }
    }

    private fun voteSubmittedEvent(voteType: VoteType): VoteUiEvent = when (voteType) {
        VoteType.PRE -> VoteUiEvent.NavigateToPostVote(battleId)
        VoteType.POST -> VoteUiEvent.NavigateToTabScreen
    }
}