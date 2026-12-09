package com.picke.presentation.ui.classroom.classshare.model

sealed interface ClassShareUiEvent {

    data object NavigateBack : ClassShareUiEvent

    data object NavigateToMyClass : ClassShareUiEvent

    data object ShowLoadFailedToast : ClassShareUiEvent

    data object ShowActionFailedToast : ClassShareUiEvent

    data object ShowInviteCopiedToast : ClassShareUiEvent

    data object ShowCodeCopiedToast : ClassShareUiEvent
}