package com.picke.presentation.ui.battleentry

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.picke.domain.feature.battle.usecase.GetBattleStatusUseCase
import com.picke.presentation.navigation.AppRoute
import com.picke.presentation.ui.battleentry.model.BattleRoutingUiAction
import com.picke.presentation.ui.battleentry.model.BattleRoutingUiEvent
import com.picke.presentation.ui.battleentry.model.BattleStep
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class BattleRoutingViewModel(
    savedStateHandle: SavedStateHandle,
    private val getBattleStatusUseCase: GetBattleStatusUseCase
) : ViewModel() {

    private val battleId: Long = savedStateHandle.toRoute<AppRoute.BattleRouting>().battleId

    private val _uiEvent = Channel<BattleRoutingUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<BattleRoutingUiEvent> = _uiEvent.receiveAsFlow()

    init {
        fetchBattleStatus()
    }

    fun onAction(action: BattleRoutingUiAction) {
        when (action) {
            BattleRoutingUiAction.BackClick -> sendEvent(BattleRoutingUiEvent.NavigateBack)
        }
    }

    private fun sendEvent(event: BattleRoutingUiEvent) {
        _uiEvent.trySend(event)
    }

    private fun fetchBattleStatus() {
        viewModelScope.launch {
            val step =
                getBattleStatusUseCase(battleId).getOrNull()?.let { BattleStep.from(it.step) }
            val event = if (step == BattleStep.COMPLETED) {
                BattleRoutingUiEvent.NavigateToPerspective(battleId)
            } else {
                BattleRoutingUiEvent.NavigateToPreVote(battleId)
            }
            sendEvent(event)
        }
    }
}