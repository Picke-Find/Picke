package com.picke.presentation.ui.my.battleproposal

import androidx.compose.foundation.text.input.TextFieldState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.picke.domain.feature.battleproposal.usecase.SubmitBattleProposalResult
import com.picke.domain.feature.battleproposal.usecase.SubmitBattleProposalUseCase
import com.picke.presentation.ui.my.battleproposal.model.BattleProposalMutation
import com.picke.presentation.ui.my.battleproposal.model.BattleProposalUiAction
import com.picke.presentation.ui.my.battleproposal.model.BattleProposalUiEvent
import com.picke.presentation.ui.my.battleproposal.model.BattleProposalUiState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class BattleProposalViewModel(
    private val submitBattleProposalUseCase: SubmitBattleProposalUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(BattleProposalUiState())
    val uiState: StateFlow<BattleProposalUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<BattleProposalUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<BattleProposalUiEvent> = _uiEvent.receiveAsFlow()

    val descriptionFieldState = TextFieldState()

    fun onAction(action: BattleProposalUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(state: BattleProposalUiState, action: BattleProposalUiAction) {
        when (action) {
            is BattleProposalUiAction.StateOnly -> Unit

            BattleProposalUiAction.BackClick -> sendEvent(BattleProposalUiEvent.NavigateBack)

            is BattleProposalUiAction.SubmitClick -> submitProposal(state, action.description)

            BattleProposalUiAction.PointShortageConfirm -> sendEvent(BattleProposalUiEvent.NavigateToExplore)
        }
    }

    private fun sendEvent(event: BattleProposalUiEvent) {
        _uiEvent.trySend(event)
    }

    private fun submitProposal(state: BattleProposalUiState, description: String) {
        if (!state.isSubmitEnabled) return

        viewModelScope.launch {
            submitBattleProposalUseCase(
                categories = state.selectedCategories.map { it.apiValue },
                topic = state.topic,
                description = description
            )
                .onSuccess { result -> handleSubmitResult(result) }
                .onFailure {
                    _uiState.update { reduce(it, BattleProposalMutation.RequestFailed) }
                    sendEvent(BattleProposalUiEvent.ShowActionFailedToast)
                }
        }
    }

    private fun handleSubmitResult(result: SubmitBattleProposalResult) {
        when (result) {
            is SubmitBattleProposalResult.Success -> {
                _uiState.update { reduce(it, BattleProposalMutation.Submitted) }
                sendEvent(BattleProposalUiEvent.ShowSubmittedToast)
                sendEvent(BattleProposalUiEvent.NavigateBack)
            }

            SubmitBattleProposalResult.NotEnoughPoints -> {
                _uiState.update { reduce(it, BattleProposalMutation.PointShortage) }
            }
        }
    }
}