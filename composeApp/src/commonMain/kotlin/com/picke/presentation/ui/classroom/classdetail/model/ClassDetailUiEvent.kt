package com.picke.presentation.ui.classroom.classdetail.model

sealed interface ClassDetailUiEvent {

    data object NavigateBack : ClassDetailUiEvent

    data object ShowLoadFailedToast : ClassDetailUiEvent

    data object ShowActionFailedToast : ClassDetailUiEvent
}