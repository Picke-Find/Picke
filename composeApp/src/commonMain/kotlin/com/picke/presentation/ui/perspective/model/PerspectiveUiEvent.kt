package com.picke.presentation.ui.perspective.model

sealed interface PerspectiveUiEvent {

    data object NavigateBack : PerspectiveUiEvent

    data class NavigateToComment(val perspectiveId: Long) : PerspectiveUiEvent

    data object ShowLoadFailedToast : PerspectiveUiEvent

    data object ShowActionFailedToast : PerspectiveUiEvent

    data object ShowOwnPerspectiveLikeToast : PerspectiveUiEvent

    data object ShowPerspectiveRequiredToast : PerspectiveUiEvent

    data object ShowReportedToast : PerspectiveUiEvent

    data object ShowAlreadyReportedToast : PerspectiveUiEvent

    data object HideKeyboard : PerspectiveUiEvent
}