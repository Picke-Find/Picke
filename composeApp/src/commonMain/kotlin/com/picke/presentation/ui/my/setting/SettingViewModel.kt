package com.picke.presentation.ui.my.setting

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.picke.domain.common.local.GetFcmTokenUseCase
import com.picke.domain.feature.auth.usecase.LogoutUseCase
import com.picke.presentation.ui.my.setting.model.SettingMutation
import com.picke.presentation.ui.my.setting.model.SettingUiAction
import com.picke.presentation.ui.my.setting.model.SettingUiEvent
import com.picke.presentation.ui.my.setting.model.SettingUiState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SettingViewModel(
    private val logoutUseCase: LogoutUseCase,
    private val getFcmTokenUseCase: GetFcmTokenUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingUiState())
    val uiState: StateFlow<SettingUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<SettingUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<SettingUiEvent> = _uiEvent.receiveAsFlow()

    fun onAction(action: SettingUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(state: SettingUiState, action: SettingUiAction) {
        when (action) {
            is SettingUiAction.StateOnly -> Unit

            SettingUiAction.BackClick -> sendEvent(SettingUiEvent.NavigateBack)

            SettingUiAction.AlarmSettingClick -> sendEvent(SettingUiEvent.NavigateToSettingAlarm)

            is SettingUiAction.PolicyClick -> sendEvent(SettingUiEvent.OpenPolicy(action.document))

            SettingUiAction.WithdrawClick -> sendEvent(SettingUiEvent.NavigateToWithdraw)

            SettingUiAction.LogoutConfirm -> logout(state)
        }
    }

    private fun sendEvent(event: SettingUiEvent) {
        _uiEvent.trySend(event)
    }

    private fun logout(state: SettingUiState) {
        if (state.isRequesting) return

        viewModelScope.launch {
            logoutUseCase(getFcmTokenUseCase())
                .onSuccess { sendEvent(SettingUiEvent.NavigateToLogin) }
                .onFailure {
                    _uiState.update { reduce(it, SettingMutation.RequestFailed) }
                    sendEvent(SettingUiEvent.ShowActionFailedToast)
                }
        }
    }
}