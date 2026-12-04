package com.picke.presentation.ui.my.setting.withdraw

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.picke.domain.feature.auth.usecase.WithdrawUseCase
import com.picke.domain.feature.mypage.usecase.GetMyPageInfoUseCase
import com.picke.presentation.ui.my.setting.withdraw.model.WithdrawMutation
import com.picke.presentation.ui.my.setting.withdraw.model.WithdrawUiAction
import com.picke.presentation.ui.my.setting.withdraw.model.WithdrawUiEvent
import com.picke.presentation.ui.my.setting.withdraw.model.WithdrawUiState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class WithdrawViewModel(
    private val getMyPageInfoUseCase: GetMyPageInfoUseCase,
    private val withdrawUseCase: WithdrawUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(WithdrawUiState())
    val uiState: StateFlow<WithdrawUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<WithdrawUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<WithdrawUiEvent> = _uiEvent.receiveAsFlow()

    init {
        fetchNickname()
    }

    fun onAction(action: WithdrawUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(state: WithdrawUiState, action: WithdrawUiAction) {
        when (action) {
            is WithdrawUiAction.StateOnly -> Unit

            WithdrawUiAction.SubmitClick -> notifyReasonRequired(state)

            WithdrawUiAction.ReturnClick -> sendEvent(WithdrawUiEvent.NavigateBack)

            WithdrawUiAction.WithdrawConfirm -> withdraw(state)
        }
    }

    private fun sendEvent(event: WithdrawUiEvent) {
        _uiEvent.trySend(event)
    }

    private fun fetchNickname() {
        viewModelScope.launch {
            getMyPageInfoUseCase()
                .onSuccess { myPage ->
                    val mutation = WithdrawMutation.NicknameLoaded(myPage.profile.nickname)
                    _uiState.update { reduce(it, mutation) }
                }
                .onFailure {
                    _uiState.update { reduce(it, WithdrawMutation.NicknameLoadFailed) }
                }
        }
    }

    private fun notifyReasonRequired(state: WithdrawUiState) {
        if (state.selectedReason != null) return

        sendEvent(WithdrawUiEvent.ShowReasonRequiredToast)
    }

    private fun withdraw(state: WithdrawUiState) {
        if (!state.isWithdrawEnabled) return
        val reason = state.selectedReason ?: return

        viewModelScope.launch {
            withdrawUseCase(reason.apiValue)
                .onSuccess { sendEvent(WithdrawUiEvent.NavigateToLogin) }
                .onFailure {
                    _uiState.update { reduce(it, WithdrawMutation.RequestFailed) }
                    sendEvent(WithdrawUiEvent.ShowActionFailedToast)
                }
        }
    }
}