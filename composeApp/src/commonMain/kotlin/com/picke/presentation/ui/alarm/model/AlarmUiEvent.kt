package com.picke.presentation.ui.alarm.model

sealed interface AlarmUiEvent {

    data object NavigateBack : AlarmUiEvent
}