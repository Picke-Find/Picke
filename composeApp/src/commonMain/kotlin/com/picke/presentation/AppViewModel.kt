package com.picke.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.picke.domain.common.local.CheckNotificationPermissionAskedUseCase
import com.picke.domain.common.local.CheckRefreshToken
import com.picke.domain.common.local.GetFcmTokenUseCase
import com.picke.domain.common.local.SaveFcmTokenUseCase
import com.picke.domain.common.local.SaveNotificationPermissionAskedUseCase
import com.picke.domain.feature.device.usecase.RegisterDeviceUseCase
import com.picke.presentation.model.AppMutation
import com.picke.presentation.model.AppUiAction
import com.picke.presentation.model.AppUiEvent
import com.picke.presentation.model.AppUiState
import com.picke.presentation.notification.PushInbox
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AppViewModel(
    private val isPushSupported: Boolean,
    private val registerDeviceUseCase: RegisterDeviceUseCase,
    private val getFcmTokenUseCase: GetFcmTokenUseCase,
    private val saveFcmTokenUseCase: SaveFcmTokenUseCase,
    private val checkRefreshToken: CheckRefreshToken,
    private val checkNotificationPermissionAskedUseCase: CheckNotificationPermissionAskedUseCase,
    private val saveNotificationPermissionAskedUseCase: SaveNotificationPermissionAskedUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AppUiState())
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<AppUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<AppUiEvent> = _uiEvent.receiveAsFlow()

    init {
        observePushToken()
    }

    fun onAction(action: AppUiAction) {
        _uiState.update { reduce(it, action) }
        handleSideEffect(action)
    }

    private fun handleSideEffect(action: AppUiAction) {
        when (action) {
            is AppUiAction.MainEnter -> {
                registerSavedPushToken()
                openNotificationPermissionSheet(action.isNewUser)
            }

            AppUiAction.NotificationPermissionAgreeClick -> agreeNotificationPermission()

            AppUiAction.NotificationPermissionSheetDismiss -> saveNotificationPermissionAskedUseCase()
        }
    }

    private fun sendEvent(event: AppUiEvent) {
        _uiEvent.trySend(event)
    }

    private fun observePushToken() {
        viewModelScope.launch {
            PushInbox.token.filterNotNull().collect { token -> savePushToken(token) }
        }
    }

    private fun registerSavedPushToken() {
        val token = getFcmTokenUseCase() ?: return

        viewModelScope.launch { registerDeviceUseCase(token) }
    }

    private fun savePushToken(token: String) {
        if (token == getFcmTokenUseCase()) return

        saveFcmTokenUseCase(token)
        if (!checkRefreshToken()) return

        viewModelScope.launch { registerDeviceUseCase(token) }
    }

    private fun openNotificationPermissionSheet(isNewUser: Boolean) {
        if (!isPushSupported || !isNewUser || checkNotificationPermissionAskedUseCase()) return

        _uiState.update { reduce(it, AppMutation.NotificationPermissionNotAsked) }
    }

    private fun agreeNotificationPermission() {
        saveNotificationPermissionAskedUseCase()
        sendEvent(AppUiEvent.RequestNotificationPermission)
    }
}