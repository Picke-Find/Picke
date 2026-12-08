package com.picke.presentation.ui.classroom.myclass.model

sealed interface MyClassUiEvent {

    data object NavigateBack : MyClassUiEvent

    data object ShowLoadFailedToast : MyClassUiEvent
}