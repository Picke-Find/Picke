package com.picke.presentation.ui.my.setting.alarm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.picke.domain.feature.mypage.usecase.GetNotificationSettingsUseCase
import com.picke.presentation.ui.my.setting.alarm.model.SettingAlarmMutation
import com.picke.presentation.ui.my.setting.alarm.model.SettingAlarmUiAction
import com.picke.presentation.ui.my.setting.alarm.model.SettingAlarmUiEvent
import com.picke.presentation.ui.my.setting.alarm.model.SettingAlarmUiState
import com.picke.presentation.ui.my.setting.alarm.model.toUiModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SettingAlarmViewModel(
    private val getNotificationSettingsUseCase: GetNotificationSettingsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingAlarmUiState())
    val uiState: StateFlow<SettingAlarmUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<SettingAlarmUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<SettingAlarmUiEvent> = _uiEvent.receiveAsFlow()

    init {
        fetchNotificationSettings()
    }

    fun onAction(action: SettingAlarmUiAction) {
        when (action) {
            SettingAlarmUiAction.BackClick -> sendEvent(SettingAlarmUiEvent.NavigateBack)
        }
    }

    private fun sendEvent(event: SettingAlarmUiEvent) {
        _uiEvent.trySend(event)
    }

    private fun fetchNotificationSettings() {
        viewModelScope.launch {
            getNotificationSettingsUseCase()
                .onSuccess { settings ->
                    _uiState.update {
                        reduce(
                            it,
                            SettingAlarmMutation.NotificationSettingsLoaded(settings.toUiModel())
                        )
                    }
                }
                .onFailure {
                    _uiState.update {
                        reduce(it, SettingAlarmMutation.NotificationSettingsLoadFailed)
                    }
                    sendEvent(SettingAlarmUiEvent.ShowLoadFailedToast)
                }
        }
    }
}