package com.picke.presentation.ui.sharedphilosophertype.model

sealed interface SharedPhilosopherTypeUiEvent {

    data object NavigateBack : SharedPhilosopherTypeUiEvent

    data object NavigateToHome : SharedPhilosopherTypeUiEvent

    data object ShowLoadFailedToast : SharedPhilosopherTypeUiEvent
}