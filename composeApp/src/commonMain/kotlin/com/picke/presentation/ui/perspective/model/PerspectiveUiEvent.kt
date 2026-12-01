package com.picke.presentation.ui.perspective.model

sealed interface PerspectiveUiEvent {

    data object NavigateBack : PerspectiveUiEvent

    data object ShowLoadFailedToast : PerspectiveUiEvent

    data object ShowActionFailedToast : PerspectiveUiEvent

    data object ShowOwnPerspectiveLikeToast : PerspectiveUiEvent

    data object HideKeyboard : PerspectiveUiEvent
}