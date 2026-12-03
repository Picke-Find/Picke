package com.picke.presentation.ui.my.model

sealed interface MyUiEvent {

    data object NavigateToSetting : MyUiEvent

    data object ShowLoadFailedToast : MyUiEvent
}