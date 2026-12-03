package com.picke.presentation.ui.my.setting

import androidx.lifecycle.ViewModel
import com.picke.presentation.ui.my.setting.model.SettingUiAction
import com.picke.presentation.ui.my.setting.model.SettingUiEvent
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow

class SettingViewModel : ViewModel() {

    private val _uiEvent = Channel<SettingUiEvent>(Channel.BUFFERED)
    val uiEvent: Flow<SettingUiEvent> = _uiEvent.receiveAsFlow()

    fun onAction(action: SettingUiAction) {
        when (action) {
            SettingUiAction.BackClick -> sendEvent(SettingUiEvent.NavigateBack)

            is SettingUiAction.PolicyClick -> sendEvent(SettingUiEvent.OpenPolicy(action.document))
        }
    }

    private fun sendEvent(event: SettingUiEvent) {
        _uiEvent.trySend(event)
    }
}