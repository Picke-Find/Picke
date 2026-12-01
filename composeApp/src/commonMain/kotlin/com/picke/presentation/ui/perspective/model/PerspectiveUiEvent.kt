package com.picke.presentation.ui.perspective.model

sealed interface PerspectiveUiEvent {

    data object NavigateBack : PerspectiveUiEvent

    data object ShowLoadFailedToast : PerspectiveUiEvent
}