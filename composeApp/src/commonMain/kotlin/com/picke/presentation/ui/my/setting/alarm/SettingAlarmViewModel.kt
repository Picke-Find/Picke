package com.picke.presentation.ui.my.setting.alarm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.picke.domain.feature.mypage.usecase.GetNotificationSettingsUseCase
import com.picke.domain.feature.mypage.usecase.UpdateNotificationSettingsUseCase
import com.picke.presentation.ui.my.setting.alarm.model.NotificationSetting
import com.picke.presentation.ui.my.setting.alarm.model.SettingAlarmMutation
import com.picke.presentation.ui.my.setting.alarm.model.SettingAlarmUiAction
import com.picke.presentation.ui.my.setting.alarm.model.SettingAlarmUiEvent
import com.picke.presentation.ui.my.setting.alarm.model.SettingAlarmUiState
import com.picke.presentation.ui.my.setting.alarm.model.toBoard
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
    private val notificationPermissionChecker: NotificationPermissionChecker,
    private val getNotificationSettingsUseCase: GetNotificationSettingsUseCase,
    private val updateNotificationSettingsUseCase: UpdateNotificationSettingsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingAlarmUiState())
    val uiState: StateFlow<SettingAlarmUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<SettingAlarmUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<SettingAlarmUiEvent> = _uiEvent.receiveAsFlow()

    init {
        fetchNotificationSettings()
    }

    fun onAction(action: SettingAlarmUiAction) {
        val previousState = _uiState.value
        _uiState.update { reduce(it, action) }
        handleSideEffect(previousState, action)
    }

    private fun handleSideEffect(state: SettingAlarmUiState, action: SettingAlarmUiAction) {
        when (action) {
            SettingAlarmUiAction.BackClick -> sendEvent(SettingAlarmUiEvent.NavigateBack)

            is SettingAlarmUiAction.SettingToggle -> {
                updateNotificationSettings(state, action.setting, action.isEnabled)
            }

            is SettingAlarmUiAction.NotificationPermissionResultReceive -> {
                enablePendingSetting(state, action.isGranted)
            }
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

    private fun updateNotificationSettings(
        state: SettingAlarmUiState,
        setting: NotificationSetting,
        isEnabled: Boolean
    ) {
        if (!state.isToggleEnabled) return
        val previousSettings = state.settings ?: return
        val updatedSettings = previousSettings.withEnabled(setting, isEnabled)

        viewModelScope.launch {
            if (isEnabled && !notificationPermissionChecker.isGranted()) {
                val mutation =
                    SettingAlarmMutation.NotificationPermissionRequired(setting, previousSettings)
                _uiState.update { reduce(it, mutation) }
                sendEvent(SettingAlarmUiEvent.RequestNotificationPermission)
                return@launch
            }

            updateNotificationSettingsUseCase(updatedSettings.toBoard())
                .onSuccess { settings ->
                    _uiState.update {
                        reduce(
                            it,
                            SettingAlarmMutation.NotificationSettingsUpdated(settings.toUiModel())
                        )
                    }
                }
                .onFailure {
                    _uiState.update {
                        reduce(
                            it,
                            SettingAlarmMutation.NotificationSettingsUpdateFailed(previousSettings)
                        )
                    }
                    sendEvent(SettingAlarmUiEvent.ShowActionFailedToast)
                }
        }
    }

    private fun enablePendingSetting(state: SettingAlarmUiState, isGranted: Boolean) {
        if (!isGranted) return
        val pendingSetting = state.pendingPermissionSetting ?: return

        updateNotificationSettings(state, pendingSetting, true)
    }
}