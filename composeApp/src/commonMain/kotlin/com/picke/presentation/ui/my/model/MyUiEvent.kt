package com.picke.presentation.ui.my.model

sealed interface MyUiEvent {

    data object ShowLoadFailedToast : MyUiEvent
}