package com.picke.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.picke.domain.common.local.CheckRefreshToken
import com.picke.domain.common.local.GetFcmTokenUseCase
import com.picke.domain.common.local.SaveFcmTokenUseCase
import com.picke.domain.feature.device.usecase.RegisterDeviceUseCase
import com.picke.presentation.model.AppUiAction
import com.picke.presentation.notification.PushInbox
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch

class AppViewModel(
    private val registerDeviceUseCase: RegisterDeviceUseCase,
    private val getFcmTokenUseCase: GetFcmTokenUseCase,
    private val saveFcmTokenUseCase: SaveFcmTokenUseCase,
    private val checkRefreshToken: CheckRefreshToken
) : ViewModel() {

    init {
        observePushToken()
    }

    fun onAction(action: AppUiAction) {
        when (action) {
            AppUiAction.MainEnter -> registerSavedPushToken()
        }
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
}