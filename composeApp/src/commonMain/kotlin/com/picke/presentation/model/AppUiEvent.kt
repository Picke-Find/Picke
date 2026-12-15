package com.picke.presentation.model

sealed interface AppUiEvent {

    data object RequestNotificationPermission : AppUiEvent
}